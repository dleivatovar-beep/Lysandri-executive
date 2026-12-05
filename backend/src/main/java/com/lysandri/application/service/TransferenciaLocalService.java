package com.lysandri.application.service;
import com.lysandri.config.CuentasBancariasProperties;
import com.lysandri.domain.model.Programa;
import com.lysandri.domain.ports.out.ProgramRepositoryPort;
import com.lysandri.adapters.in.web.dto.CreateOrderRequest;
import com.lysandri.adapters.out.database.entity.UsuarioEntity;
import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Profile;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import java.util.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
@Service @RequiredArgsConstructor
@Profile("original-dev & !production & !prod & !clone & !test")
@ConditionalOnProperty(name="app.transferencia-local.enabled",havingValue="true")
public class TransferenciaLocalService {
 private final JdbcTemplate jdbc;
 private final ProgramRepositoryPort programas;
 private final CuentasBancariasProperties bancos;
 private final com.lysandri.security.JwtService jwt;
 @org.springframework.beans.factory.annotation.Value("${moodle.verification.ttl-hours:168}") private long ttlHours=168;
 public boolean habilita(Programa p){return !p.isComercialmenteDisponible(java.time.Clock.systemUTC(), ttlHours) && p.isActivo() && p.getPrecio()!=null && p.getPrecio().signum()>0 && "USD".equals(p.getMoneda()) && bancos.obtenerCuentas().stream().anyMatch(c->"interbank-oficial".equals(c.getId())&&c.isActivo()&&"USD".equals(c.getMoneda()));}
 @Transactional public Map<String,Object> registrar(UsuarioEntity usuario,CreateOrderRequest r){
  if(!"TRANSFERENCIA".equals(r.getMetodoPago()) || r.getClaveIdempotencia()==null || r.getClaveIdempotencia().isBlank() || r.getClaveIdempotencia().length()>150) throw new IllegalArgumentException("Usa transferencia y una clave de registro válida.");
  String propietario;
  String nombre;
  String correo;
  if(usuario!=null){
   propietario=usuario.getIdUser().toString();
   nombre=(usuario.getNombres()+" "+usuario.getApellidos()).trim();
   correo=usuario.getEmail();
  }else{
   var claims=jwt.validateGuestCheckoutToken(r.getGuestSessionToken());
   correo=r.getEmail()==null?"":r.getEmail().trim().toLowerCase(Locale.ROOT);
   nombre=r.getNombreCompleto()==null?"":r.getNombreCompleto().trim();
   if(claims==null||claims.sessionId()==null||claims.sessionId().isBlank()||claims.email()==null||!claims.email().equalsIgnoreCase(correo)||correo.length()>200||!correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")||nombre.length()<3||nombre.length()>160)
    throw new IllegalArgumentException("La sesión de invitado no es válida para este correo. Vuelve a iniciar la compra.");
   propietario="G-"+hash(claims.sessionId());
  }
  var ids=r.getProgramaIds();
  if(ids==null||ids.isEmpty()||ids.size()>30||ids.stream().anyMatch(i->i==null||i<=0)||new HashSet<>(ids).size()!=ids.size())throw new IllegalArgumentException("Selecciona programas válidos sin duplicarlos.");
  var elegidos=programas.buscarPorIds(ids).stream().sorted(Comparator.comparing(Programa::getIdPrograma)).toList();
  if(elegidos.size()!=ids.size()||elegidos.stream().anyMatch(p->!habilita(p)))throw new IllegalArgumentException("Un programa no permite verificar la transferencia en dólares.");
  var total=elegidos.stream().map(Programa::getPrecio).reduce(BigDecimal.ZERO,BigDecimal::add);
  String clave="LOCAL-"+propietario+"-"+hash(r.getClaveIdempotencia());
  var inserted=jdbc.queryForList("INSERT INTO sandbox_orders(codigo_orden,clave_idempotencia,total,moneda,estado,comprador_nombre,comprador_email) VALUES (?, ?, ?, 'USD', 'PRACTICA', ?, ?) ON CONFLICT(clave_idempotencia) DO NOTHING RETURNING id",Long.class,"LOCAL-"+UUID.randomUUID(),clave,total,nombre,correo);
  if(!inserted.isEmpty())for(var p:elegidos)jdbc.update("INSERT INTO sandbox_order_items(sandbox_order_id,id_programa,titulo,precio_unitario,cantidad,subtotal) VALUES(?,?,?,?,1,?)",inserted.get(0),p.getIdPrograma(),p.getTitulo(),p.getPrecio(),p.getPrecio());
  var cab=jdbc.queryForMap("SELECT id,codigo_orden,total,comprador_nombre,comprador_email FROM sandbox_orders WHERE clave_idempotencia=?",clave);
  var anteriores=jdbc.queryForList("SELECT id_programa FROM sandbox_order_items WHERE sandbox_order_id=? ORDER BY id_programa",Long.class,cab.get("id"));
  if(!nombre.equals(cab.get("comprador_nombre"))||!correo.equals(cab.get("comprador_email"))||!anteriores.equals(elegidos.stream().map(Programa::getIdPrograma).toList())||total.compareTo((BigDecimal)cab.get("total"))!=0)throw new ResponseStatusException(HttpStatus.CONFLICT,"La verificación previa tiene otros programas o importes. Inicia una nueva orden.");
  return Map.of("codigoOrden",cab.get("codigo_orden"),"verificacionLocal",true,"estado","PRACTICA","moneda","USD","total",cab.get("total"));
 }
 public List<Map<String,Object>> listar(){return jdbc.query("SELECT o.codigo_orden,o.total,o.moneda,o.comprador_nombre,o.creado_en,string_agg(i.titulo, ', ' ORDER BY i.id_programa) programas FROM sandbox_orders o JOIN sandbox_order_items i ON i.sandbox_order_id=o.id WHERE o.codigo_orden LIKE 'LOCAL-%' GROUP BY o.id ORDER BY o.creado_en DESC LIMIT 200",(rs,n)->Map.<String,Object>of("codigoOrden",rs.getString(1),"total",rs.getBigDecimal(2),"moneda",rs.getString(3),"nombre",rs.getString(4),"fecha",rs.getTimestamp(5).toInstant().toString(),"programas",rs.getString(6)));}
 private String hash(String valor){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(valor.getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
}
