package com.lysandri.application.service;
import com.lysandri.domain.model.*;
import com.lysandri.domain.model.SolicitudSoporte.*;
import com.lysandri.domain.ports.out.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class SoporteServiceTest {
 private final SoporteRepositoryPort repo=mock(SoporteRepositoryPort.class);
 private final UserRepositoryPort usuarios=mock(UserRepositoryPort.class);
 private final SoporteService service=new SoporteService(repo,usuarios);
 private SoporteService.Nuevo nuevo(){return new SoporteService.Nuevo(Categoria.PAGO,"Cliente de prueba","cliente@example.test","","Necesito consultar mi pago de un programa.");}
 @Test void invitadoRecibeUnTokenPeroEnLaBaseSoloSeGuardaSuHuella(){
  var captor=org.mockito.ArgumentCaptor.forClass(SolicitudSoporte.class);
  var r=service.crear(null,nuevo());verify(repo).crear(captor.capture());
  var guardada=captor.getValue();assertNotNull(r.tokenSeguimiento());assertNotEquals(r.tokenSeguimiento(),guardada.seguimientoHash());assertEquals(64,guardada.seguimientoHash().length());assertEquals("Contabilidad",guardada.area());
  when(repo.buscar(r.referencia())).thenReturn(Optional.of(guardada));
  assertEquals(r.referencia(),service.seguimiento(r.referencia(),r.tokenSeguimiento(),null).referencia());
  assertThrows(AccessDeniedException.class,()->service.seguimiento(r.referencia(),"incorrecto",null));
 }
 @Test void elUsuarioAutenticadoNoPuedeSuplantarElCorreoNiElNombreDelFormulario(){
  when(usuarios.buscarPorId(7L)).thenReturn(Optional.of(Usuario.builder().idUser(7L).nombres("Nombre real").apellidos("Apellido").email("propio@example.test").activo(true).build()));
  var r=service.crear(7L,nuevo());var captor=org.mockito.ArgumentCaptor.forClass(SolicitudSoporte.class);verify(repo).crear(captor.capture());assertEquals("propio@example.test",captor.getValue().email());assertEquals(7L,captor.getValue().idUsuario());assertNull(r.tokenSeguimiento());
 }
 @Test void unUsuarioNoConsultaElCasoDeOtroNiUsandoUnToken(){
  var guardada=new SolicitudSoporte(1L,"ATC-000000000001",7L,Categoria.PAGO,"Contabilidad",Estado.PENDIENTE,"Cliente","c@example.test","","Mensaje","","hash",null,null,0);
  when(repo.buscar(guardada.referencia())).thenReturn(Optional.of(guardada));
  assertThrows(AccessDeniedException.class,()->service.seguimiento(guardada.referencia(),"token",8L));
  assertEquals(guardada,service.seguimiento(guardada.referencia(),null,7L));
 }
 @Test void noResuelveSinUnaRespuestaYDetectaUnaEdicionConcurrente(){
  var s=new SolicitudSoporte(1L,"ATC-000000000001",7L,Categoria.PAGO,"Contabilidad",Estado.PENDIENTE,"Cliente","c@example.test","","Mensaje","","hash",null,null,0);
  when(repo.buscar(s.referencia())).thenReturn(Optional.of(s));
  assertThrows(IllegalArgumentException.class,()->service.actualizar(s.referencia(),Estado.RESUELTA,"",9L,0));
  assertThrows(ConcurrentModificationException.class,()->service.actualizar(s.referencia(),Estado.RESUELTA,"Respuesta para el cliente.",9L,0));
 }
 @Test void unaSolicitudSinNombreOCorreoValidosNoSeGuarda(){
  assertThrows(IllegalArgumentException.class,()->service.crear(null,new SoporteService.Nuevo(Categoria.GENERAL,"","mal","","Mensaje suficientemente largo")));verifyNoInteractions(repo);
 }
 @Test void lasListasPersonalesSeLimitanAlPropietarioAunqueElRepositorioDevuelvaDatosDeMas(){
  when(repo.porUsuario(7L)).thenReturn(List.of(new SolicitudSoporte(1L,"ATC-000000000001",8L,Categoria.PAGO,"Contabilidad",Estado.PENDIENTE,"Otro","otro@example.test","","Mensaje","","hash",null,null,0)));
  assertTrue(service.propias(7L).isEmpty());assertThrows(AccessDeniedException.class,()->service.propias(null));
 }
 @Test void laHuellaNuncaSeSerializaEnLasRespuestasJson() throws Exception {
  var s=new SolicitudSoporte(1L,"ATC-000000000001",null,Categoria.PAGO,"Contabilidad",Estado.PENDIENTE,"Cliente","c@example.test","","Mensaje","","secreto-hash",null,null,0);
  String json=new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(s);assertFalse(json.contains("secreto-hash"));assertFalse(json.contains("seguimientoHash"));
 }
}
