package com.lysandri.application.service;
import com.lysandri.domain.model.*;
import com.lysandri.domain.ports.out.*;
import com.lysandri.domain.ports.in.ChatRagUseCase.ChatRagCommand;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class AtencionClienteServiceTest {
 private final OrderRepositoryPort ordenes=mock(OrderRepositoryPort.class);
 private final DocumentoRepositoryPort docs=mock(DocumentoRepositoryPort.class);
 private final SoporteService soporte=mock(SoporteService.class);
 private final AtencionClienteService servicio=new AtencionClienteService(ordenes,docs,soporte);
 private ChatRagCommand q(String q,Long usuario){return new ChatRagCommand(q,"prueba",usuario,null);}
 @Test void lasSeisCategoriasOrientanConFuenteYUnaAccionReal(){
  var casos=Map.of("Cómo me inscribo en un curso?","INSCRIPCION","Ya pagué, dónde envío mi comprobante?","PAGO",
    "No puedo entrar a mi cuenta, qué hago?","ACCESO","Dónde encuentro mis clases y materiales?","AULA_VIRTUAL",
    "Cómo solicito mi certificado?","CERTIFICADO","Quiero presentar un reclamo","RECLAMO");
  for(var e:casos.entrySet()) {var r=servicio.responder(q(e.getKey(),null));assertNotNull(r,e.getKey());assertNotNull(r.respuesta());assertFalse(r.respuesta().isBlank());assertFalse(r.fuentes().isEmpty());assertTrue(r.acciones().stream().anyMatch(a->e.getValue().equals(a.categoria())));}
  verifyNoInteractions(ordenes,soporte);
 }
 @Test void elCursoConContrasenasContinuaPorRagYNoSeConfundeConRecuperarCuenta(){
  assertNull(servicio.responder(q("Qué aprenderé sobre contraseñas en Ciberseguridad Corporativa?",null)));
  assertNull(servicio.responder(q("Qué temas enseña el curso de inteligencia artificial?",null)));
 }
 @Test void elInvitadoNoConsultaDatosDeNingunaCuenta(){
  var r=servicio.responder(q("Ya aprobaron mi pago?",null));assertTrue(r.respuesta().contains("Inicia sesión"));verifyNoInteractions(ordenes);
 }
 @Test void nuncaDevuelveComprasDeOtraPersonaNiConfirmaUnAccesoPendiente(){
  var propia=Orden.builder().idUser(7L).codigoOrden("mia").estadoOrden(EstadoOrden.PAGADO).estadoAprovisionamiento(EstadoAprovisionamiento.FALLIDO).build();
  var ajena=Orden.builder().idUser(8L).codigoOrden("ajena-secreta").estadoOrden(EstadoOrden.PAGADO).build();
  when(ordenes.buscarPorUsuario(7L)).thenReturn(List.of(propia,ajena));
  var r=servicio.responder(q("Ya aprobaron mi pago?",7L));assertTrue(r.respuesta().contains("Pago confirmado"));assertTrue(r.respuesta().contains("pendiente de revisión"));assertFalse(r.respuesta().contains("ajena-secreta"));
 }
 @Test void unCodigoAjenoNoCambiaElUsuarioConsultado(){
  when(ordenes.buscarPorUsuario(7L)).thenReturn(List.of(Orden.builder().idUser(7L).codigoOrden("otra").estadoOrden(EstadoOrden.PENDIENTE).build()));
  var r=servicio.responder(q("Estado de mi compra 00000000-0000-0000-0000-000000000008",7L));
  assertTrue(r.respuesta().contains("No encuentro"));verify(ordenes).buscarPorUsuario(7L);verify(ordenes,never()).buscarPorCodigo(anyString());
 }
 @Test void elPagoPendienteNoSeConvierteEnAulaHabilitadaPorUnIndicadorAislado(){
  when(ordenes.buscarPorUsuario(7L)).thenReturn(List.of(Orden.builder().idUser(7L).codigoOrden("pendiente").estadoOrden(EstadoOrden.PENDIENTE).moodleMatriculaSincronizada(true).build()));
  assertTrue(servicio.compras(7L).get(0).aula().contains("no tiene un acceso confirmado"));
 }
 @Test void unaGuiaVigenteSubidaDesdeAdministracionReemplazaLaOrientacionBase(){
  when(docs.buscarPorTitulo(AtencionClienteService.TITULO,128)).thenReturn(List.of(DocumentoChunk.builder().idDocumento(55L).contenido("Registra tu comprobante por el canal autorizado de Administración.")
   .metadata(Map.of("estado","VIGENTE","seccion","Pagos","version","2")).build()));
  var r=servicio.responder(q("Ya pagué, dónde envío mi comprobante?",null));assertTrue(r.respuesta().contains("canal autorizado"));assertEquals(55L,r.fuentes().get(0).idDocumento());
 }
 @Test void hablarConUnaPersonaOfreceElFormularioPeroNoCreaUnCasoSinConfirmar(){
  var r=servicio.responder(q("Necesito hablar con una persona",null));assertTrue(r.acciones().stream().anyMatch(a->a.tipo().equals("SOLICITUD")));verifyNoInteractions(soporte);
 }
}
