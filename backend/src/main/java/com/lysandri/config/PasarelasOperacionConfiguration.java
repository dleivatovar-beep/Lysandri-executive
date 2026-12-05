package com.lysandri.config;
import com.lysandri.adapters.out.payment.*;
import com.lysandri.domain.ports.out.PaymentPort;
import com.lysandri.domain.model.Orden;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Configuration @Profile("operacion | production | prod")
public class PasarelasOperacionConfiguration {
 private String valor(Environment e,String clave){return e.getProperty(clave,"");}
 @Bean("izipayPaymentAdapter") public PaymentPort izipay(Environment e){
  if(!e.getProperty("izipay.enabled",Boolean.class,false))return new NoDisponible();
  return new IzipayPaymentAdapter(valor(e,"izipay.shop-id"),valor(e,"izipay.api-key"),valor(e,"izipay.public-key"),valor(e,"izipay.sha256-key"),valor(e,"izipay.endpoint"),valor(e,"izipay.success-url"),valor(e,"izipay.cancel-url"),e);
 }
 @Bean("stripePaymentAdapter") public PaymentPort stripe(Environment e){
  if(!e.getProperty("stripe.enabled",Boolean.class,false))return new NoDisponible();
  if(!valor(e,"stripe.api-key").startsWith("sk_live_"))throw new IllegalStateException("La pasarela operativa requiere credenciales de producción.");
  return new StripePaymentAdapter(valor(e,"stripe.api-key"),valor(e,"stripe.success-url"),valor(e,"stripe.cancel-url"),e);
 }
 static class NoDisponible implements PaymentPort {
  public PaymentSessionResult crearSesionPago(Orden o,String email,String nombre){throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Este medio de pago no está habilitado.");}
  public boolean verificarPagoCompletado(String id){throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Este medio de pago no está habilitado.");}
 }
}
