package com.lysandri.application.service;
import com.lysandri.config.CuentasBancariasProperties;
import com.lysandri.domain.ports.out.ProgramRepositoryPort;
import com.lysandri.adapters.in.web.dto.CreateOrderRequest;
import com.lysandri.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class TransferenciaLocalGuestTest {
 @Test void unInvitadoSinTokenNoConsultaNiGuardaOrdenes(){
  var jdbc=mock(JdbcTemplate.class);var programas=mock(ProgramRepositoryPort.class);var jwt=mock(JwtService.class);
  var servicio=new TransferenciaLocalService(jdbc,programas,new CuentasBancariasProperties(),jwt);
  var r=new CreateOrderRequest();r.setMetodoPago("TRANSFERENCIA");r.setClaveIdempotencia("verificacion-invitado");
  assertThrows(IllegalArgumentException.class,()->servicio.registrar(null,r));verifyNoInteractions(jdbc,programas);
 }
 @Test void noAceptaLaSesionFirmadaDeOtroCorreo(){
  var jdbc=mock(JdbcTemplate.class);var programas=mock(ProgramRepositoryPort.class);var jwt=mock(JwtService.class);
  when(jwt.validateGuestCheckoutToken("token-otro-correo")).thenReturn(new JwtService.GuestSessionClaims("sesion","otro@example.org"));
  var servicio=new TransferenciaLocalService(jdbc,programas,new CuentasBancariasProperties(),jwt);
  var r=new CreateOrderRequest();r.setMetodoPago("TRANSFERENCIA");r.setClaveIdempotencia("verificacion-invitado");r.setGuestSessionToken("token-otro-correo");r.setEmail("cliente@example.org");r.setNombreCompleto("Cliente Invitado");
  assertThrows(IllegalArgumentException.class,()->servicio.registrar(null,r));verifyNoInteractions(jdbc,programas);
 }
}
