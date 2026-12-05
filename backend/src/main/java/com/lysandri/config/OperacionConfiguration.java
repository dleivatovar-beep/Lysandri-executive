package com.lysandri.config;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import jakarta.annotation.PostConstruct;
import java.util.*;
@Configuration @Profile("operacion | production | prod")
public class OperacionConfiguration {
 private final Environment env;
 public OperacionConfiguration(Environment env){this.env=env;}
 @PostConstruct public void validar(){
  if(env.getProperty("app.mail.enabled",Boolean.class,false)) {
   String provider=env.getProperty("app.mail.provider","smtp");
   if(!"credencialesmyempresa@gmail.com".equalsIgnoreCase(env.getProperty("spring.mail.username","")))
    throw new IllegalStateException("Configura el remitente institucional autorizado.");
   if("gmail-oauth".equals(provider)) {
    for(String key:List.of("app.mail.google.client-id","app.mail.google.client-secret","app.mail.google.refresh-token"))
     if(env.getProperty(key,"").isBlank())throw new IllegalStateException("Falta completar la autorización de Google para el envío de correos.");
   } else if(!"smtp".equals(provider)||env.getProperty("spring.mail.password","").isBlank())
    throw new IllegalStateException("Configura un proveedor de correo válido y su credencial de envío.");
  }
  var perfiles=Arrays.asList(env.getActiveProfiles());
  if(env.getProperty("app.internal-registration.local-enabled",Boolean.class,false) && (!perfiles.contains("original-dev") || perfiles.contains("prod") || perfiles.contains("production")))
   throw new IllegalStateException("El registro directo de roles solo está disponible en el equipo local autorizado.");
  if(Arrays.stream(env.getActiveProfiles()).anyMatch(p->Set.of("sandbox","pmv","test").contains(p)))
   throw new IllegalStateException("El modo operativo no permite perfiles de simulación.");
  if(env.getProperty("purchase.sandbox.enabled",Boolean.class,false)||env.getProperty("app.internal-registration.enabled",Boolean.class,false)||env.getProperty("llm.mock-allowed",Boolean.class,false))
   throw new IllegalStateException("Desactiva la compra simulada, el registro público de personal y los modelos ficticios para operar.");
 }
}
