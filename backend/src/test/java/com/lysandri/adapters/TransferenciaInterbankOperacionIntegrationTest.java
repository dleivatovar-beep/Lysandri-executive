package com.lysandri.adapters;
import com.lysandri.domain.ports.in.BuyCourseUseCase;
import com.lysandri.domain.ports.out.*;
import com.lysandri.domain.model.*;
import com.lysandri.config.CuentasBancariasProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.jdbc.core.JdbcTemplate;
import org.junit.jupiter.api.Test;
import java.util.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@SpringBootTest(properties={"app.manual-payments.post-processing-enabled=false","app.outbox.activation.enabled=false"})
@ActiveProfiles("test")
class TransferenciaInterbankOperacionIntegrationTest extends PostgresTestDatabase {
 @Autowired BuyCourseUseCase compras;
 @Autowired com.lysandri.domain.ports.in.CatalogUseCase catalogo;
 @Autowired JdbcTemplate jdbc;
 @Autowired CuentasBancariasProperties bancos;
 @MockBean LmsClientPort lms;
 @MockBean BillingPort billing;
 @MockBean NotificationPort email;
 @Test void checkoutComercialYAbonoInterbankPersistenSinActivarServiciosExternos(){
  String marker="integracion-"+UUID.randomUUID();
  Long user=jdbc.queryForObject("INSERT INTO usuario(nombres,apellidos,email,passw,rol,activo,pendiente_activacion) VALUES('Cliente','Temporal',?,'hash-solo-fixture','ESTUDIANTE',true,false) RETURNING id_user",Long.class,marker+"@example.test");
  Long programa=jdbc.queryForObject("INSERT INTO programa(titulo,slug,precio,moneda,activo,precio_aprobado,moodle_course_id,moodle_verificado,moodle_verificado_en,moodle_estado_verificacion) VALUES('Programa temporal',?,12.50,'USD',true,true,?,false,null,'PENDIENTE_VERIFICACION') RETURNING id_programa",Long.class,marker,800000000L+new Random().nextInt(100000000));
  jdbc.update("UPDATE programa SET precio_aprobado=false WHERE id_programa=?",programa);
  var actualizacion=com.lysandri.adapters.in.web.dto.ActualizarProgramaRequest.builder().precio(new BigDecimal("12.50")).moneda("USD").precioAprobado(true).activo(true).build();
  var actualizado=catalogo.actualizarPrograma(programa,actualizacion.toCommand());assertTrue(actualizado.isPrecioAprobado());assertTrue(actualizado.isActivo());assertFalse(actualizado.isMoodleVerificado());
  var visible=catalogo.consultarDisponibilidadCompra(List.of(programa)).get(0);
  assertTrue(visible.isTransferenciaDisponible());assertFalse(visible.isMoodleVerificado());assertFalse(visible.isPagoOnlineDisponible());assertTrue(visible.getDisponibleParaCompra());
  assertThrows(IllegalArgumentException.class,()->compras.iniciarCompra(new BuyCourseUseCase.CreateOrderCommand(user,List.of(programa))));
  var command=new BuyCourseUseCase.CreateOrderCommand(user,List.of(programa),null,null,"BOLETA","70809010","Cliente Temporal","TRANSFERENCIA",null,marker,null);
  var checkout=compras.iniciarCompra(command);var pendiente=compras.obtenerOrdenPorCodigo(checkout.codigoOrden());assertEquals(EstadoOrden.PENDIENTE,pendiente.getEstadoOrden());
  assertNull(pendiente.getItems().get(0).getMoodleCourseId());assertEquals("PENDIENTE_ASIGNACION",pendiente.getItems().get(0).getOrigenMoodleCourseId());
  var banco=bancos.getInterbank();assertTrue(banco.isActivo());String op="TEST-"+UUID.randomUUID();
  var abono=new BuyCourseUseCase.ConfirmarPagoManualCommand(op,"INTERBANK",banco.getNumeroCuenta(),new BigDecimal("12.50"),"USD",OffsetDateTime.now().minusMinutes(1),"TRANSFERENCIA","Verificación aislada","Solo fixture","encargado@example.test");
  var pagada=compras.confirmarPagoManual(pendiente.getIdOrden(),abono);assertEquals(EstadoOrden.PAGADO,pagada.getEstadoOrden());assertEquals(EstadoAprovisionamiento.PENDIENTE,pagada.getEstadoAprovisionamiento());assertEquals("encargado@example.test",pagada.getAprobadoPor());assertNotNull(pagada.getFechaAbono());assertNotNull(pagada.getFechaAprobacion());
  assertEquals("PAGADO",jdbc.queryForObject("SELECT estado_orden FROM ordenes WHERE id_orden=?",String.class,pagada.getIdOrden()));
  var repeated=compras.confirmarPagoManual(pendiente.getIdOrden(),abono);assertEquals(pagada.getIdOrden(),repeated.getIdOrden());
  var otra=compras.iniciarCompra(new BuyCourseUseCase.CreateOrderCommand(user,List.of(programa),null,null,"BOLETA","70809010","Cliente Temporal","TRANSFERENCIA",null,marker+"-otra",null));
  var segunda=compras.obtenerOrdenPorCodigo(otra.codigoOrden());assertThrows(IllegalStateException.class,()->compras.confirmarPagoManual(segunda.getIdOrden(),abono));assertEquals(EstadoOrden.PENDIENTE,compras.obtenerOrdenPorCodigo(otra.codigoOrden()).getEstadoOrden());
  verifyNoInteractions(lms,billing,email);
 }
}
