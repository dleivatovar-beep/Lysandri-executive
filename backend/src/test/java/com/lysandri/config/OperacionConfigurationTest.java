package com.lysandri.config;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import com.lysandri.domain.ports.out.PaymentPort;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
class OperacionConfigurationTest {
 @Test void aceptaOAuthSinContrasenaSMTP(){var e=new MockEnvironment().withProperty("app.mail.enabled","true").withProperty("app.mail.provider","gmail-oauth").withProperty("spring.mail.username","credencialesmyempresa@gmail.com").withProperty("app.mail.google.client-id","test-id").withProperty("app.mail.google.client-secret","test-secret").withProperty("app.mail.google.refresh-token","test-refresh");assertDoesNotThrow(()->new OperacionConfiguration(e).validar());}
 @Test void rechazaOAuthIncompleto(){var e=new MockEnvironment().withProperty("app.mail.enabled","true").withProperty("app.mail.provider","gmail-oauth").withProperty("spring.mail.username","credencialesmyempresa@gmail.com");assertThrows(IllegalStateException.class,()->new OperacionConfiguration(e).validar());}

 @Test void aceptaNuevoRemitenteConCredencial(){var e=new MockEnvironment().withProperty("app.mail.enabled","true").withProperty("spring.mail.username","credencialesmyempresa@gmail.com").withProperty("spring.mail.password","credencial-de-prueba");assertDoesNotThrow(()->new OperacionConfiguration(e).validar());}
 @Test void exigeCredencialDelNuevoRemitente(){var e=new MockEnvironment().withProperty("app.mail.enabled","true").withProperty("spring.mail.username","credencialesmyempresa@gmail.com");assertThrows(IllegalStateException.class,()->new OperacionConfiguration(e).validar());}
 @Test void rechazaRemitenteAnteriorAlHabilitarCorreo(){var e=new MockEnvironment().withProperty("app.mail.enabled","true").withProperty("spring.mail.username","lysandriideaslab@gmail.com").withProperty("spring.mail.password","credencial-de-prueba");assertThrows(IllegalStateException.class,()->new OperacionConfiguration(e).validar());}

 @Test void modoOperativoDeshabilitaVerificacionesLocales() throws Exception {
  var fuentes=new org.springframework.boot.env.YamlPropertySourceLoader().load("operacion",new org.springframework.core.io.ClassPathResource("application-operacion.yml"));
  assertEquals(false,fuentes.get(0).getProperty("app.transferencia-local.enabled"));
 }
 @Test void permiteRegistroDirectoDesdeOriginalDev(){var e=new MockEnvironment().withProperty("app.internal-registration.local-enabled","true");e.setActiveProfiles("original-dev","operacion");assertDoesNotThrow(()->new OperacionConfiguration(e).validar());}
 @Test void impideRegistroLocalEnProduccion(){var e=new MockEnvironment().withProperty("app.internal-registration.local-enabled","true");e.setActiveProfiles("production");assertThrows(IllegalStateException.class,()->new OperacionConfiguration(e).validar());}
 @Test void impideMezclarSimulacionConOperacion(){var e=new MockEnvironment();e.setActiveProfiles("operacion","sandbox");assertThrows(IllegalStateException.class,()->new OperacionConfiguration(e).validar());}
 @Test void impideRegistroPublicoDeAdministradores(){var e=new MockEnvironment().withProperty("app.internal-registration.enabled","true");assertThrows(IllegalStateException.class,()->new OperacionConfiguration(e).validar());}
 @Test void impideComprasFicticias(){var e=new MockEnvironment().withProperty("purchase.sandbox.enabled","true");assertThrows(IllegalStateException.class,()->new OperacionConfiguration(e).validar());}
 @Test void perfilProductivoArrancaSinPasarelaYNoConfirmaPagos(){try(var c=new AnnotationConfigApplicationContext()){
  c.getEnvironment().setActiveProfiles("production");c.register(PasarelasOperacionConfiguration.class);c.refresh();
  for(String nombre:new String[]{"izipayPaymentAdapter","stripePaymentAdapter"}){var port=c.getBean(nombre,PaymentPort.class);assertThrows(ResponseStatusException.class,()->port.crearSesionPago(null,"qa@example.test","QA"));assertThrows(ResponseStatusException.class,()->port.verificarPagoCompletado("referencia"));}
 }}
 @Test void modoOperativoRechazaClavesStripeDePrueba(){var e=new MockEnvironment().withProperty("stripe.enabled","true").withProperty("stripe.api-key","sk_test_example");assertThrows(IllegalStateException.class,()->new PasarelasOperacionConfiguration().stripe(e));}
}
