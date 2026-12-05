package com.lysandri.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.security.SecureRandom;
import java.net.URI;

@Service @RequiredArgsConstructor
public class RecuperacionManualService {
 private final JdbcTemplate jdbc;
 private final PlatformTransactionManager transactions;
 private final PasswordEncoder passwords;
 private final RecuperacionService recovery;
 @Value("${app.recovery.frontend-url:http://127.0.0.1:3000}") private String frontend="http://127.0.0.1:3000";
 private final ConcurrentHashMap<String,Window> windows=new ConcurrentHashMap<>();
 private record Window(long inicio,int cantidad){}
 public record Solicitud(UUID referencia,String nombre,String email,String telefono,String estado,OffsetDateTime creada,OffsetDateTime resuelta,String verificacion,Long responsable){}
 public record Permiso(String enlace,int minutos){}
 private synchronized void limitar(String key,int max){
  long now=System.currentTimeMillis();windows.entrySet().removeIf(e->now-e.getValue().inicio()>900000);
  var w=windows.get(key);
  if(w==null){if(windows.size()>=10000)throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Espera unos minutos antes de volver a intentarlo.");w=new Window(now,0);}
  if(w.cantidad()>=max)throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Espera unos minutos antes de volver a intentarlo.");
  windows.put(key,new Window(w.inicio(),w.cantidad()+1));
 }
 public UUID solicitar(String nombre,String email,String telefono,String ip){
  String correo=email.trim().toLowerCase(Locale.ROOT);
  limitar("ip:"+RecuperacionService.hash(ip),10);limitar("correo:"+RecuperacionService.hash(correo),3);
  UUID id=UUID.randomUUID();
  // Same public response for existing and unknown accounts; never accept passwords here.
  jdbc.update("INSERT INTO recuperacion_manual(referencia,nombre,email,telefono) VALUES (?,?,?,?)",id,nombre.trim(),correo,telefono.trim());
  return id;
 }
 public List<Solicitud> listar(){return jdbc.query("""
  SELECT m.*, CASE WHEN m.estado='AUTORIZADA' AND c.fecha_uso IS NOT NULL THEN 'COMPLETADA'
   WHEN m.estado='AUTORIZADA' AND (c.fecha_revocacion IS NOT NULL OR c.fecha_expiracion<=clock_timestamp()) THEN 'VENCIDA'
   ELSE m.estado END AS estado_visible FROM recuperacion_manual m
  LEFT JOIN recuperacion_cuenta c ON c.id_recuperacion=m.id_recuperacion ORDER BY m.creada DESC LIMIT 200
  """,(rs,n)->new Solicitud(rs.getObject("referencia",UUID.class),rs.getString("nombre"),rs.getString("email"),rs.getString("telefono"),rs.getString("estado_visible"),rs.getObject("creada",OffsetDateTime.class),rs.getObject("resuelta",OffsetDateTime.class),rs.getString("verificacion"),(Long)rs.getObject("responsable")));}
 public void establecerPassword(UUID referencia,long actor,String clave,boolean identidadVerificada,String nota,String nueva){
  if(nueva==null||nueva.length()<10||nueva.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)
   throw new IllegalArgumentException("La nueva contraseña debe tener al menos 10 caracteres y hasta 72 bytes.");
  if(nota==null||nota.trim().length()<15||nota.length()>1000)throw new IllegalArgumentException("Describe cómo verificaste la identidad con al menos 15 caracteres.");
  new TransactionTemplate(transactions).executeWithoutResult(tx->{
   String audit="Contraseña restablecida por el administrador. "+nota.trim();
   Permiso permiso=resolver(referencia,actor,clave,true,identidadVerificada,audit.substring(0,Math.min(audit.length(),1000)));
   String hash=jdbc.queryForObject("SELECT u.passw FROM usuario u JOIN recuperacion_cuenta c ON c.id_user=u.id_user JOIN recuperacion_manual m ON m.id_recuperacion=c.id_recuperacion WHERE m.referencia=?",String.class,referencia);
   if(passwords.matches(nueva,hash))throw new IllegalArgumentException("La nueva contraseña debe ser diferente de la actual.");
   // Consume the authorization inside the same transaction; no link is returned or sent.
   recovery.confirmar(permiso.enlace().substring(permiso.enlace().indexOf("#recuperar=")+11),nueva,"administrador:"+actor);
  });
 }
 public Permiso resolver(UUID referencia,long actor,String clave,boolean autorizar,boolean identidadVerificada,String nota){
  limitar("admin:"+actor,10);
  if(nota==null||nota.trim().length()<15||nota.length()>1000)throw new IllegalArgumentException("Describe la comprobación realizada, con al menos 15 caracteres y sin contraseñas ni documentos completos.");
  if(autorizar&&!identidadVerificada)throw new IllegalArgumentException("Verifica primero la identidad de la persona.");
  String base=frontend.replaceAll("/+$", "");var uri=URI.create(base);
  if(uri.getHost()==null||!("https".equals(uri.getScheme())||("http".equals(uri.getScheme())&&Set.of("localhost","127.0.0.1").contains(uri.getHost())))||uri.getUserInfo()!=null||uri.getQuery()!=null||uri.getFragment()!=null||!uri.getPath().isEmpty())throw new IllegalStateException("Configura la dirección autorizada de recuperación.");
  return new TransactionTemplate(transactions).execute(tx->{
   var hashes=jdbc.queryForList("SELECT passw FROM usuario WHERE id_user=? AND rol='ADMIN' AND activo=true AND bloqueado_admin=false AND pendiente_activacion=false",String.class,actor);
   if(hashes.isEmpty()||clave==null||!passwords.matches(clave,hashes.get(0)))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"No se pudo verificar la contraseña del encargado.");
   var rows=jdbc.queryForList("SELECT email,estado FROM recuperacion_manual WHERE referencia=? FOR UPDATE",referencia);
   if(rows.isEmpty())throw new IllegalArgumentException("Solicitud no disponible.");
   if(!"PENDIENTE".equals(rows.get(0).get("estado")))throw new ResponseStatusException(HttpStatus.CONFLICT,"La solicitud ya fue atendida. Actualiza la lista.");
   if(!autorizar){jdbc.update("UPDATE recuperacion_manual SET estado='RECHAZADA',resuelta=clock_timestamp(),responsable=?,verificacion=? WHERE referencia=?",actor,nota.trim(),referencia);return new Permiso(null,0);}
   var ids=jdbc.queryForList("SELECT id_user FROM usuario WHERE lower(email)=? AND activo=true AND bloqueado_admin=false AND pendiente_activacion=false FOR UPDATE",Long.class,rows.get(0).get("email"));
   if(ids.isEmpty())throw new IllegalArgumentException("No existe una cuenta habilitada para esta solicitud. Recházala después de revisar los datos.");
   long target=ids.get(0);if(target==actor)throw new IllegalArgumentException("Otro administrador debe verificar la recuperación de tu propia cuenta.");
   byte[] bytes=new byte[32];new SecureRandom().nextBytes(bytes);String token=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
   jdbc.update("UPDATE recuperacion_cuenta SET fecha_revocacion=clock_timestamp(),enlace_cifrado=NULL WHERE id_user=? AND fecha_uso IS NULL AND fecha_revocacion IS NULL",target);
   Long recovery=jdbc.queryForObject("""
    INSERT INTO recuperacion_cuenta(id_user,token_hash,enlace_cifrado,estado_correo,fecha_expiracion)
    VALUES (?,?,NULL,'ENVIADO',clock_timestamp()+interval '15 minutes') RETURNING id_recuperacion
    """,Long.class,target,RecuperacionService.hash(token));
   jdbc.update("UPDATE recuperacion_manual SET estado='AUTORIZADA',resuelta=clock_timestamp(),responsable=?,verificacion=?,id_recuperacion=? WHERE referencia=?",actor,nota.trim(),recovery,referencia);
   return new Permiso(base+"/intranet#recuperar="+token,15);
  });
 }
}
