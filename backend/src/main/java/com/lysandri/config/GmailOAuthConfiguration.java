package com.lysandri.config;
import com.lysandri.adapters.out.notification.GmailOAuthMailSender;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
@Configuration
@ConditionalOnProperty(name="app.mail.provider",havingValue="gmail-oauth")
public class GmailOAuthConfiguration {
 @Bean JavaMailSender gmailOAuthSender(Environment env){
  var factory=new SimpleClientHttpRequestFactory();factory.setConnectTimeout(5000);factory.setReadTimeout(10000);
  return new GmailOAuthMailSender(RestClient.builder().requestFactory(factory).build(),
   env.getRequiredProperty("app.mail.google.client-id"),env.getRequiredProperty("app.mail.google.client-secret"),
   env.getRequiredProperty("app.mail.google.refresh-token"),env.getRequiredProperty("spring.mail.username"));
 }
}
