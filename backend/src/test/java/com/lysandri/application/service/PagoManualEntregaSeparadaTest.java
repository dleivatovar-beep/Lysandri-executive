package com.lysandri.application.service;
import com.lysandri.domain.model.*;
import com.lysandri.domain.ports.in.BuyCourseUseCase;
import com.lysandri.domain.ports.out.*;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class PagoManualEntregaSeparadaTest {
 @Test void confirmaSoloElPagoSinEjecutarEntregaNiFacturacion(){
  var tx=mock(OrderFinancialTransactionService.class);var lms=mock(LmsClientPort.class);var bill=mock(BillingPort.class);var email=mock(NotificationPort.class);
  var s=new BuyCourseService(mock(OrderRepositoryPort.class),mock(UserRepositoryPort.class),mock(ProgramRepositoryPort.class),mock(PaymentPort.class),mock(PaymentPort.class),lms,bill,email,tx,mock(UserActivationPort.class),mock(PasswordEncoder.class));
  ReflectionTestUtils.setField(s,"procesarAccesosTrasPagoManual",false);
  var command=new BuyCourseUseCase.ConfirmarPagoManualCommand("OP-1","TRANSFERENCIA","Validado");
  var paid=Orden.builder().idOrden(1L).estadoOrden(EstadoOrden.PAGADO).estadoAprovisionamiento(EstadoAprovisionamiento.PENDIENTE).build();
  when(tx.confirmarPagoManualFinanciero(1L,command)).thenReturn(paid);
  assertSame(paid,s.confirmarPagoManual(1L,command));assertEquals(EstadoAprovisionamiento.PENDIENTE,paid.getEstadoAprovisionamiento());
  verify(tx).confirmarPagoManualFinanciero(1L,command);verifyNoMoreInteractions(tx);verifyNoInteractions(lms,bill,email);
 }
 @Test void unAbonoInvalidoNoSeConvierteEnPagoConfirmado(){
  var tx=mock(OrderFinancialTransactionService.class);var lms=mock(LmsClientPort.class);var bill=mock(BillingPort.class);var email=mock(NotificationPort.class);
  var s=new BuyCourseService(mock(OrderRepositoryPort.class),mock(UserRepositoryPort.class),mock(ProgramRepositoryPort.class),mock(PaymentPort.class),mock(PaymentPort.class),lms,bill,email,tx,mock(UserActivationPort.class),mock(PasswordEncoder.class));
  ReflectionTestUtils.setField(s,"procesarAccesosTrasPagoManual",false);
  var command=new BuyCourseUseCase.ConfirmarPagoManualCommand("OP-1","TRANSFERENCIA","Validado");
  when(tx.confirmarPagoManualFinanciero(1L,command)).thenThrow(new IllegalArgumentException("Importe diferente"));
  assertThrows(IllegalArgumentException.class,()->s.confirmarPagoManual(1L,command));verifyNoInteractions(lms,bill,email);
 }
 @Test void unCursoListoParaVentaNoSeDesviaALaVerificacionLocal(){
  var bancos=new com.lysandri.config.CuentasBancariasProperties();bancos.setInterbank(new com.lysandri.config.CuentasBancariasProperties.CuentaConfig("INTERBANK","Titular","USD","","123456","123456789",true));
  var s=new TransferenciaLocalService(mock(org.springframework.jdbc.core.JdbcTemplate.class),mock(ProgramRepositoryPort.class),bancos,mock(com.lysandri.security.JwtService.class));
  var p=Programa.builder().activo(true).precio(new java.math.BigDecimal("89")).moneda("USD").precioAprobado(false).build();assertTrue(s.habilita(p));
  p.setPrecioAprobado(true);p.setMoodleVerificado(true);p.setMoodleVerificadoEn(java.time.OffsetDateTime.now());assertFalse(s.habilita(p));
 }
}
