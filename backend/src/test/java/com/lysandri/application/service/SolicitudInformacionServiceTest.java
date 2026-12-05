package com.lysandri.application.service;
import com.lysandri.domain.model.SolicitudInformacion;
import com.lysandri.domain.ports.out.SolicitudInformacionRepositoryPort;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class SolicitudInformacionServiceTest {
 private final SolicitudInformacionRepositoryPort repo=mock(SolicitudInformacionRepositoryPort.class);
 private final SolicitudInformacionService service=new SolicitudInformacionService(repo);
 @Test void rechazaEstadosInvalidosSinGuardar(){for(String estado:new String[]{"NO_VALIDO","", "BORRADA"})assertThrows(IllegalArgumentException.class,()->service.actualizarEstado(1L,estado));assertThrows(IllegalArgumentException.class,()->service.actualizarEstado(1L,null));verifyNoInteractions(repo);}
 @Test void normalizaYGuardaUnEstadoValido(){var s=SolicitudInformacion.builder().idSolicitud(1L).estado("PENDIENTE").build();when(repo.buscarPorId(1L)).thenReturn(Optional.of(s));when(repo.guardar(s)).thenReturn(s);assertEquals("CONTACTADA",service.actualizarEstado(1L," contactada ").getEstado());verify(repo).guardar(s);}
 @Test void solicitudInexistenteDevuelve404(){when(repo.buscarPorId(1L)).thenReturn(Optional.empty());assertEquals(404,assertThrows(ResponseStatusException.class,()->service.obtenerPorId(1L)).getStatusCode().value());}
 @Test void eliminarVerificaLaExistencia(){when(repo.buscarPorId(1L)).thenReturn(Optional.empty());assertThrows(ResponseStatusException.class,()->service.eliminarSolicitud(1L));verify(repo,never()).eliminar(any());}
}
