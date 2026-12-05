package com.lysandri.adapters;
import com.lysandri.application.service.*;
import com.lysandri.domain.ports.out.NotificationPort;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"app.recovery.email-enabled=false","app.outbox.activation.enabled=false"})
@AutoConfigureMockMvc @ActiveProfiles("test")
class RecuperacionManualIntegrationTest extends PostgresTestDatabase {
 @Autowired JdbcTemplate jdbc;@Autowired PasswordEncoder encoder;@Autowired RecuperacionManualService manual;@Autowired RecuperacionService recovery;@Autowired MockMvc mvc;@Autowired ObjectMapper json;
 @MockBean NotificationPort mail;
 final String password="AnteriorTemporal123!",nueva="NuevaTemporal987!";
 record User(long id,String email){}
 User user(String rol){String email="manual-"+UUID.randomUUID()+"@example.org";long id=jdbc.queryForObject("INSERT INTO usuario(nombres,apellidos,email,passw,rol,activo,bloqueado_admin,pendiente_activacion) VALUES('Temporal','Manual',?,?,?,true,false,false) RETURNING id_user",Long.class,email,encoder.encode(password),rol);return new User(id,email);}
 String login(User u)throws Exception{return json.readTree(mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(json.writeValueAsString(Map.of("email",u.email(),"password",password)))).andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).path("token").asText();}
 UUID solicitar(User u){return manual.solicitar("Persona temporal",u.email(),"+51987654321",UUID.randomUUID().toString());}

 @Test void administradorRestableceSinExponerClaveAnterior()throws Exception{
  var cliente=user("CLIENTE");var admin=user("ADMIN");String previousToken=login(cliente),adminToken=login(admin);UUID ref=solicitar(cliente);
  mvc.perform(post("/api/v1/admin/recuperaciones/"+ref+"/password").header("Authorization","Bearer "+adminToken).contentType("application/json").content(json.writeValueAsString(Map.of("identidadVerificada",true,"nota","Identidad comprobada personalmente con el titular.","password",password,"nueva",nueva)))).andExpect(status().isOk()).andExpect(header().string("Cache-Control","no-store")).andExpect(jsonPath("$.enlace").doesNotExist());
  String stored=jdbc.queryForObject("SELECT passw FROM usuario WHERE id_user=?",String.class,cliente.id());assertNotEquals(nueva,stored);assertTrue(encoder.matches(nueva,stored));assertFalse(encoder.matches(password,stored));
  assertEquals("COMPLETADA",manual.listar().stream().filter(x->x.referencia().equals(ref)).findFirst().orElseThrow().estado());
  mvc.perform(get("/api/v1/auth/me").header("Authorization","Bearer "+previousToken)).andExpect(status().isUnauthorized());
  assertEquals(0,jdbc.queryForObject("SELECT count(*) FROM recuperacion_cuenta WHERE id_user=? AND fecha_uso IS NULL AND fecha_revocacion IS NULL",Integer.class,cliente.id()));
 }
 @Test void nuevaClaveIgualRevierteSolicitudYPermiso(){var cliente=user("CLIENTE");var admin=user("ADMIN");UUID ref=solicitar(cliente);assertThrows(IllegalArgumentException.class,()->manual.establecerPassword(ref,admin.id(),password,true,"Verificación presencial completada por el encargado.",password));assertEquals("PENDIENTE",jdbc.queryForObject("SELECT estado FROM recuperacion_manual WHERE referencia=?",String.class,ref));assertEquals(0,jdbc.queryForObject("SELECT count(*) FROM recuperacion_cuenta WHERE id_user=?",Integer.class,cliente.id()));}
 @Test void cambioDirectoExigeVerificacionYCredencial(){var cliente=user("CLIENTE");var admin=user("ADMIN");UUID ref=solicitar(cliente);assertThrows(IllegalArgumentException.class,()->manual.establecerPassword(ref,admin.id(),password,false,"Todavía no se comprobó la identidad del solicitante.",nueva));assertThrows(org.springframework.web.server.ResponseStatusException.class,()->manual.establecerPassword(ref,admin.id(),"incorrecta",true,"Verificación presencial completada por el encargado.",nueva));assertTrue(encoder.matches(password,jdbc.queryForObject("SELECT passw FROM usuario WHERE id_user=?",String.class,cliente.id())));}
 @Test void solicitudPublicaRevisionYConsumoSinCorreos()throws Exception{
  var cliente=user("CLIENTE");var admin=user("ADMIN");String sesionCliente=login(cliente),sesionAdmin=login(admin);
  var response=mvc.perform(post("/api/v1/auth/recuperacion-manual").contentType("application/json").content(json.writeValueAsString(Map.of("nombre","Cliente temporal","email",cliente.email(),"telefono","+51987654321")))).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();UUID ref=UUID.fromString(json.readTree(response).path("referencia").asText());
  mvc.perform(get("/api/v1/admin/recuperaciones")).andExpect(status().isUnauthorized());
  mvc.perform(get("/api/v1/admin/recuperaciones").header("Authorization","Bearer "+sesionCliente)).andExpect(status().isForbidden());
  mvc.perform(post("/api/v1/admin/recuperaciones/"+ref+"/resolver").header("Authorization","Bearer "+sesionAdmin).contentType("application/json").content(json.writeValueAsString(Map.of("autorizar",true,"identidadVerificada",true,"nota","Identidad verificada en persona por el responsable.","password","Incorrecta123!")))).andExpect(status().isForbidden());
  assertThrows(IllegalArgumentException.class,()->manual.resolver(ref,admin.id(),password,true,false,"Sin verificar la identidad todavía."));
  var permiso=manual.resolver(ref,admin.id(),password,true,true,"Identidad verificada en persona por el responsable.");assertEquals(15,permiso.minutos());String token=permiso.enlace().split("recuperar=")[1];
  assertEquals(0,jdbc.queryForObject("SELECT count(*) FROM recuperacion_cuenta WHERE token_hash=?",Integer.class,token));assertEquals(0,jdbc.queryForObject("SELECT count(*) FROM recuperacion_cuenta WHERE id_user=? AND (enlace_cifrado IS NOT NULL OR estado_correo='PENDIENTE')",Integer.class,cliente.id()));
  mvc.perform(post("/api/v1/auth/restablecer-contrasena").contentType("application/json").content(json.writeValueAsString(Map.of("token",token,"password",nueva)))).andExpect(status().isOk());
  assertTrue(encoder.matches(nueva,jdbc.queryForObject("SELECT passw FROM usuario WHERE id_user=?",String.class,cliente.id())));
  mvc.perform(get("/api/v1/auth/me").header("Authorization","Bearer "+sesionCliente)).andExpect(status().isUnauthorized());
  assertThrows(IllegalArgumentException.class,()->recovery.confirmar(token,nueva,"again"));assertEquals("COMPLETADA",manual.listar().stream().filter(x->x.referencia().equals(ref)).findFirst().orElseThrow().estado());verifyNoInteractions(mail);
 }
 @Test void desconocidoNoRecibeAutorizacionYSePuedeRechazar(){var admin=user("ADMIN");UUID ref=manual.solicitar("Temporal","desconocido-"+UUID.randomUUID()+"@example.org","+51987654321","unknown");assertThrows(IllegalArgumentException.class,()->manual.resolver(ref,admin.id(),password,true,true,"Revisado por el responsable en persona."));manual.resolver(ref,admin.id(),password,false,false,"No se encontró una cuenta habilitada para la persona.");assertEquals("RECHAZADA",manual.listar().stream().filter(x->x.referencia().equals(ref)).findFirst().orElseThrow().estado());}
 @Test void enlaceVencidoYCuentaBloqueadaNoPermitenRecuperar(){var cliente=user("CLIENTE");var admin=user("ADMIN");UUID ref=solicitar(cliente);var link=manual.resolver(ref,admin.id(),password,true,true,"Verificación presencial completada por el encargado.");String token=link.enlace().split("recuperar=")[1];jdbc.update("UPDATE recuperacion_cuenta SET fecha_expiracion=clock_timestamp()-interval '1 minute' WHERE id_user=?",cliente.id());assertThrows(IllegalArgumentException.class,()->recovery.confirmar(token,nueva,"expired"));UUID blocked=solicitar(cliente);jdbc.update("UPDATE usuario SET bloqueado_admin=true WHERE id_user=?",cliente.id());assertThrows(IllegalArgumentException.class,()->manual.resolver(blocked,admin.id(),password,true,true,"Verificación presencial completada por el encargado."));}
 @Test void aprobacionConcurrenteSoloEmiteUnPermiso()throws Exception{var cliente=user("CLIENTE");var admin=user("ADMIN");UUID ref=solicitar(cliente);ExecutorService pool=Executors.newFixedThreadPool(2);try{Callable<Boolean> task=()->{try{manual.resolver(ref,admin.id(),password,true,true,"Identidad verificada mediante contacto registrado.");return true;}catch(org.springframework.web.server.ResponseStatusException e){assertEquals(409,e.getStatusCode().value());return false;}};var results=pool.invokeAll(List.of(task,task));int successes=0;for(var f:results)if(f.get())successes++;assertEquals(1,successes);assertEquals(1,jdbc.queryForObject("SELECT count(*) FROM recuperacion_cuenta WHERE id_user=?",Integer.class,cliente.id()));}finally{pool.shutdownNow();}}
 @Test void deshabilitaEmisionPorCorreoYLimitaSolicitudes()throws Exception{mvc.perform(post("/api/v1/auth/recuperar-contrasena").contentType("application/json").content("{\"email\":\"cliente@example.org\"}")).andExpect(status().isGone());String email="rate-"+UUID.randomUUID()+"@example.org";for(int i=0;i<3;i++)manual.solicitar("Temporal",email,"+51987654321","rate-ip");assertThrows(org.springframework.web.server.ResponseStatusException.class,()->manual.solicitar("Temporal",email,"+51987654321","rate-ip"));}
}
