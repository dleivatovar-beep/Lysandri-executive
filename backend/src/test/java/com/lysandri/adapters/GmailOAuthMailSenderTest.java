package com.lysandri.adapters;
import com.lysandri.adapters.out.notification.GmailOAuthMailSender;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.mail.*;
import org.springframework.http.MediaType;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.ExpectedCount.*;
class GmailOAuthMailSenderTest {
 private final RestClient.Builder builder=RestClient.builder();
 private final MockRestServiceServer server=MockRestServiceServer.bindTo(builder).build();
 private final GmailOAuthMailSender sender=new GmailOAuthMailSender(builder.build(),"client-test","secret-test","refresh-test","credencialesmyempresa@gmail.com");
 private SimpleMailMessage message(){var m=new SimpleMailMessage();m.setFrom("credencialesmyempresa@gmail.com");m.setTo("cliente@example.org");m.setSubject("Recupera tu cuenta");m.setText("Enlace de recuperación");return m;}
 @Test void renuevaAutorizacionYReutilizaToken(){
  server.expect(once(),requestTo("https://oauth2.googleapis.com/token")).andExpect(content().string(org.hamcrest.Matchers.containsString("grant_type=refresh_token"))).andRespond(withSuccess("{\"access_token\":\"test-access\",\"expires_in\":3600}",MediaType.APPLICATION_JSON));
  server.expect(times(2),requestTo("https://gmail.googleapis.com/gmail/v1/users/me/messages/send")).andExpect(header("Authorization","Bearer test-access")).andExpect(jsonPath("$.raw").isNotEmpty()).andRespond(withSuccess("{\"id\":\"accepted-test\"}",MediaType.APPLICATION_JSON));
  sender.send(message());sender.send(message());server.verify();
 }

 @Test void tokenRechazadoSeRenuevaUnaVez(){
  server.expect(requestTo("https://oauth2.googleapis.com/token")).andRespond(withSuccess("{\"access_token\":\"old-access\",\"expires_in\":3600}",MediaType.APPLICATION_JSON));
  server.expect(requestTo("https://gmail.googleapis.com/gmail/v1/users/me/messages/send")).andExpect(header("Authorization","Bearer old-access")).andRespond(withUnauthorizedRequest());
  server.expect(requestTo("https://oauth2.googleapis.com/token")).andRespond(withSuccess("{\"access_token\":\"new-access\",\"expires_in\":3600}",MediaType.APPLICATION_JSON));
  server.expect(requestTo("https://gmail.googleapis.com/gmail/v1/users/me/messages/send")).andExpect(header("Authorization","Bearer new-access")).andRespond(withSuccess("{\"id\":\"accepted\"}",MediaType.APPLICATION_JSON));
  sender.send(message());server.verify();
 }
 @Test void rechazoDeGoogleNoExponeCredenciales(){
  server.expect(requestTo("https://oauth2.googleapis.com/token")).andRespond(withBadRequest().body("refresh-test secret-test"));
  var e=assertThrows(MailAuthenticationException.class,()->sender.send(message()));assertFalse(e.toString().contains("secret-test"));assertFalse(e.toString().contains("refresh-test"));server.verify();
 }
 @Test void noEnviaConOtroRemitente(){var m=message();m.setFrom("otro@example.org");assertThrows(MailSendException.class,()->sender.send(m));server.verify();}
 @Test void falloAlEnviarNoSeConfirmaComoExito(){
  server.expect(requestTo("https://oauth2.googleapis.com/token")).andRespond(withSuccess("{\"access_token\":\"test-access\",\"expires_in\":3600}",MediaType.APPLICATION_JSON));
  server.expect(requestTo("https://gmail.googleapis.com/gmail/v1/users/me/messages/send")).andRespond(withServerError());
  assertThrows(MailSendException.class,()->sender.send(message()));server.verify();
 }
}
