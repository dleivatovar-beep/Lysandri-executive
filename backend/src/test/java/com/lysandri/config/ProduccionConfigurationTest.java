package com.lysandri.config;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import static org.junit.jupiter.api.Assertions.*;
class ProduccionConfigurationTest {
 private MockEnvironment valido(){var e=new MockEnvironment();e.setActiveProfiles("production");
 e.setProperty("jwt.secret","0123456789abcdefFEDCBA9876543210-0123456789abcdefFEDCBA9876543210-AA");
 e.setProperty("app.security.activation-encryption-key","Activacion-Segura-734ZKmp2458Ytdjp390Wcfa");
 e.setProperty("app.frontend.url","https://formacion.empresa.pe");e.setProperty("app.recovery.frontend-url","https://formacion.empresa.pe");e.setProperty("cors.allowed-origins","https://formacion.empresa.pe");
 e.setProperty("spring.datasource.url","jdbc:postgresql://db:5432/lysandri_db");e.setProperty("spring.datasource.username","lysandri_app");e.setProperty("spring.datasource.password","Base-Segura-469ZKmp2458Ytdjp390Wcfa");
 e.setProperty("spring.flyway.user","lysandri_admin");e.setProperty("spring.flyway.password","Migrador-Seguro-793ZKmp2458Ytdjp390Wcfa");return e;}
 @Test void admiteConfiguracionProductivaExplicita(){assertDoesNotThrow(()->new ProduccionConfiguration(valido()).validar());}
 @Test void rechazaTransferenciasLocales(){var e=valido();e.setProperty("app.transferencia-local.enabled","true");assertThrows(IllegalStateException.class,()->new ProduccionConfiguration(e).validar());}
 @Test void rechazaHttp(){var e=valido();e.setProperty("app.frontend.url","http://formacion.empresa.pe");assertThrows(IllegalStateException.class,()->new ProduccionConfiguration(e).validar());}
 @Test void rechazaCorsAbierto(){var e=valido();e.setProperty("cors.allowed-origins","*");assertThrows(IllegalStateException.class,()->new ProduccionConfiguration(e).validar());}
 @Test void rechazaCorsAjeno(){var e=valido();e.setProperty("cors.allowed-origins","https://otro.empresa.pe");assertThrows(IllegalStateException.class,()->new ProduccionConfiguration(e).validar());}
 @Test void rechazaClavesDeEjemplo(){var e=valido();e.setProperty("spring.datasource.password","lysandri_app_secret_2026");assertThrows(IllegalStateException.class,()->new ProduccionConfiguration(e).validar());}
 @Test void rechazaPerfilLocal(){var e=valido();e.setActiveProfiles("production","original-dev");assertThrows(IllegalStateException.class,()->new ProduccionConfiguration(e).validar());}
 @Test void rechazaBaseConUsuarioAdministrador(){var e=valido();e.setProperty("spring.datasource.username","postgres");assertThrows(IllegalStateException.class,()->new ProduccionConfiguration(e).validar());}
 @Test void rechazaMismaIdentidadDeMigracion(){var e=valido();e.setProperty("spring.flyway.user","lysandri_app");assertThrows(IllegalStateException.class,()->new ProduccionConfiguration(e).validar());}
 @Test void rechazaRegistroSinCorreo(){var e=valido();e.setProperty("app.public-registration.enabled","true");assertThrows(IllegalStateException.class,()->new ProduccionConfiguration(e).validar());}
 @Test void admiteRegistroConCorreoYActivacion(){var e=valido();e.setProperty("app.public-registration.enabled","true");e.setProperty("app.mail.enabled","true");e.setProperty("app.outbox.activation.enabled","true");assertDoesNotThrow(()->new ProduccionConfiguration(e).validar());}
 @Test void rechazaRegistroPublicoDeRolesInternos(){var e=valido();e.setProperty("app.internal-registration.local-enabled","true");assertThrows(IllegalStateException.class,()->new ProduccionConfiguration(e).validar());}
}
