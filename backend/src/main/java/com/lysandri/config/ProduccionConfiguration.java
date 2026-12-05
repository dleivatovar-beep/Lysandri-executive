package com.lysandri.config;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import java.net.URI;
import java.util.*;

/** Falla antes de operar si quedan configuraciones locales o claves de ejemplo. */
@Configuration
@Profile("production | prod")
public class ProduccionConfiguration {
    private final Environment env;
    public ProduccionConfiguration(Environment env){this.env=env;}
    @PostConstruct public void validar(){
        if(env.getProperty("app.transferencia-local.enabled",Boolean.class,false))fail("Desactiva las verificaciones locales de transferencia antes de publicar.");
        if(Arrays.stream(env.getActiveProfiles()).anyMatch(Set.of("original-dev","clone","sandbox","test","pmv")::contains))
            fail("No se puede combinar producción con perfiles locales o de pruebas.");
        secreto("jwt.secret",64);secreto("app.security.activation-encryption-key",32);
        if(env.getProperty("jwt.secret","").equals(env.getProperty("app.security.activation-encryption-key","")))
            fail("Usa claves distintas para las sesiones y para el cifrado de activaciones.");
        String origen=https("app.frontend.url");
        if(!origen.equals(https("app.recovery.frontend-url")))fail("La recuperación de cuenta debe usar el mismo origen HTTPS del frontend.");
        String cors=env.getProperty("cors.allowed-origins","");
        if(cors.isBlank())fail("Configura explícitamente los orígenes HTTPS permitidos.");
        for(String valor:cors.split(",")){String permitido=origenHttps(valor.trim());if(!permitido.equals(origen))fail("CORS debe permitir exclusivamente el origen del frontend publicado.");}
        String jdbc=env.getProperty("spring.datasource.url","");
        if(!jdbc.startsWith("jdbc:postgresql://"))fail("Configura una base PostgreSQL para producción.");
        String usuario=env.getProperty("spring.datasource.username","");
        if(usuario.isBlank()||Set.of("postgres","lysandri_admin").contains(usuario))fail("La aplicación necesita un usuario de base de datos sin permisos administrativos.");
        secreto("spring.datasource.password",16);
        if(env.getProperty("spring.flyway.enabled",Boolean.class,true)){
            String migrador=env.getProperty("spring.flyway.user","");
            if(migrador.isBlank()||migrador.equals(usuario))fail("Las migraciones requieren una identidad diferente de la aplicación.");
            secreto("spring.flyway.password",16);
        }
        if(env.getProperty("app.internal-registration.enabled",Boolean.class,false)||env.getProperty("app.internal-registration.local-enabled",Boolean.class,false))
            fail("El registro público de personal debe estar deshabilitado en producción.");
        if(env.getProperty("app.public-registration.enabled",Boolean.class,false)&&(!env.getProperty("app.mail.enabled",Boolean.class,false)||!env.getProperty("app.outbox.activation.enabled",Boolean.class,false)))
            fail("El registro público requiere correo saliente y entrega de activaciones habilitados.");
    }
    private void secreto(String clave,int minimo){
        String valor=env.getProperty(clave,"");String texto=valor.toLowerCase(Locale.ROOT);
        if(valor.length()<minimo||texto.contains("secret_2026")||texto.contains("cambiar")||texto.contains("reemplazar")||texto.contains("example")||texto.startsWith("404e635266556a586e32")||valor.chars().distinct().count()<12)
            fail("Configura una credencial exclusiva y segura para "+clave+".");
    }
    private String https(String clave){return origenHttps(env.getProperty(clave,""));}
    private String origenHttps(String valor){
        try {var uri=URI.create(valor);String host=uri.getHost();
            if(!"https".equalsIgnoreCase(uri.getScheme())||host==null||uri.getUserInfo()!=null||uri.getQuery()!=null||uri.getFragment()!=null||!Set.of("","/").contains(uri.getPath())||host.equalsIgnoreCase("localhost")||host.equals("127.0.0.1")||host.equals("::1")||host.equalsIgnoreCase("example.com")||host.endsWith(".example.com"))throw new IllegalArgumentException();
            return "https://"+host.toLowerCase(Locale.ROOT)+(uri.getPort()==-1||uri.getPort()==443?"":":"+uri.getPort());
        }catch(IllegalArgumentException e){throw new IllegalStateException("Define un origen HTTPS real y sin rutas para frontend, recuperación y CORS.");}
    }
    private static void fail(String texto){throw new IllegalStateException(texto);}
}
