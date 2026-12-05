package com.lysandri.adapters.out.notification;

import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.*;
import org.springframework.mail.javamail.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.*;
import java.time.Instant;
import java.util.*;

/** Sends MIME through Gmail's API. No account password or SMTP login. */
public final class GmailOAuthMailSender implements JavaMailSender {
    private final JavaMailSenderImpl mime = new JavaMailSenderImpl();
    private final RestClient http;
    private final String clientId, clientSecret, refreshToken, sender;
    private String accessToken;
    private Instant expires = Instant.EPOCH;
    public GmailOAuthMailSender(RestClient http, String clientId, String clientSecret, String refreshToken, String sender) {
        this.http=http; this.clientId=clientId; this.clientSecret=clientSecret; this.refreshToken=refreshToken; this.sender=sender;
    }
    private synchronized String token() {
        if(accessToken!=null && Instant.now().isBefore(expires)) return accessToken;
        var form=new LinkedMultiValueMap<String,String>();
        form.add("client_id",clientId);form.add("client_secret",clientSecret);
        form.add("refresh_token",refreshToken);form.add("grant_type","refresh_token");
        try {
            JsonNode body=http.post().uri("https://oauth2.googleapis.com/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form).retrieve().body(JsonNode.class);
            if(body==null || body.path("access_token").asText().isBlank() || body.path("expires_in").asLong()<=60)
                throw new MailAuthenticationException("Google no devolvió una autorización válida.");
            accessToken=body.path("access_token").asText();
            expires=Instant.now().plusSeconds(body.path("expires_in").asLong()-60);
            return accessToken;
        } catch(MailAuthenticationException e){throw e;}
        catch(Exception e){throw new MailAuthenticationException("No se pudo renovar la autorización del correo de Google. Revisa su configuración.");}
    }
    private synchronized void invalidate(){accessToken=null;expires=Instant.EPOCH;}
    @Override public MimeMessage createMimeMessage(){return mime.createMimeMessage();}
    @Override public MimeMessage createMimeMessage(InputStream content){return mime.createMimeMessage(content);}
    @Override public void send(MimeMessage message) throws MailException {
        final String raw;
        try {
            var from=message.getFrom();
            if(from==null || from.length!=1 || !(from[0] instanceof jakarta.mail.internet.InternetAddress address) || !sender.equalsIgnoreCase(address.getAddress()))
                throw new MailSendException("El remitente no coincide con el correo autorizado.");
            message.saveChanges();var bytes=new ByteArrayOutputStream();message.writeTo(bytes);
            raw=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes.toByteArray());
        } catch(MailException e){throw e;}
        catch(Exception e){throw new MailPreparationException("No se pudo preparar el correo.");}
        for(int attempt=0;attempt<2;attempt++) {
            String credential=token();
            try {
                JsonNode response=http.post().uri("https://gmail.googleapis.com/gmail/v1/users/me/messages/send")
                    .header("Authorization","Bearer "+credential).contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("raw",raw)).retrieve().body(JsonNode.class);
                if(response==null || response.path("id").asText().isBlank()) throw new MailSendException("Google no confirmó la aceptación del correo.");
                return;
            } catch(RestClientResponseException e) {
                if(e.getStatusCode().value()==401 && attempt==0){invalidate();continue;}
                throw new MailSendException("Google rechazó el envío. Revisa la autorización y los límites del correo.");
            } catch(MailException e){throw e;}
            catch(Exception e){throw new MailSendException("No se pudo confirmar el envío con Google. Inténtalo más tarde.");}
        }
    }
    @Override public void send(MimeMessage... messages){for(var m:messages)send(m);}
    @Override public void send(MimeMessagePreparator preparator){var m=createMimeMessage();try{preparator.prepare(m);}catch(Exception e){throw new MailPreparationException("No se pudo preparar el correo.");}send(m);}
    @Override public void send(MimeMessagePreparator... preparators){for(var p:preparators)send(p);}
    @Override public void send(SimpleMailMessage message){var m=new MimeMailMessage(createMimeMessage());message.copyTo(m);send(m.getMimeMessage());}
    @Override public void send(SimpleMailMessage... messages){for(var m:messages)send(m);}
}
