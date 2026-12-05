package com.lysandri.application.service;
import com.lysandri.domain.model.*;
import com.lysandri.domain.ports.out.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class InscripcionAdministrativaServiceTest {
 @Mock InscripcionRepositoryPort repo; @Mock UserRepositoryPort users; @Mock ProgramRepositoryPort programs;
 @InjectMocks InscripcionAdministrativaService service;
 InscripcionAdministrativa row(Long teacher,long version){return new InscripcionAdministrativa(10L,1L,"Ejecutivo",2L,"Programa",null,"REGISTRADA",teacher,null,version);}
 void valid(){when(users.buscarPorId(1L)).thenReturn(Optional.of(Usuario.builder().idUser(1L).rol(RolUsuario.CLIENTE).activo(true).build()));when(programs.buscarPorId(2L)).thenReturn(Optional.of(Programa.builder().activo(true).build()));}
 @Test void registraClienteYAudita(){valid();when(repo.crear(1L,2L)).thenReturn(Optional.of(row(null,0)));assertEquals(10L,service.registrar(1L,2L,5L).id());verify(repo).evento(10L,"REGISTRADA",5L,null,null);}
 @Test void rechazaDuplicado(){valid();when(repo.crear(1L,2L)).thenReturn(Optional.empty());assertEquals(409,assertThrows(ResponseStatusException.class,()->service.registrar(1L,2L,5L)).getStatusCode().value());verify(repo,never()).evento(any(),any(),any(),any(),any());}
 @Test void rechazaCuentaInactiva(){when(users.buscarPorId(1L)).thenReturn(Optional.of(Usuario.builder().rol(RolUsuario.CLIENTE).activo(false).build()));assertThrows(IllegalArgumentException.class,()->service.registrar(1L,2L,5L));verifyNoInteractions(repo);}
 @Test void rechazaCuentaBloqueada(){when(users.buscarPorId(1L)).thenReturn(Optional.of(Usuario.builder().rol(RolUsuario.CLIENTE).activo(true).bloqueadoAdmin(true).build()));assertThrows(IllegalArgumentException.class,()->service.registrar(1L,2L,5L));verifyNoInteractions(repo);}
 @Test void rechazaAdminComoEstudiante(){when(users.buscarPorId(1L)).thenReturn(Optional.of(Usuario.builder().rol(RolUsuario.ADMIN).activo(true).build()));assertThrows(IllegalArgumentException.class,()->service.registrar(1L,2L,5L));verifyNoInteractions(repo);}
 @Test void rechazaProgramaInactivo(){when(users.buscarPorId(1L)).thenReturn(Optional.of(Usuario.builder().rol(RolUsuario.ESTUDIANTE).activo(true).build()));when(programs.buscarPorId(2L)).thenReturn(Optional.of(Programa.builder().activo(false).build()));assertThrows(IllegalArgumentException.class,()->service.registrar(1L,2L,5L));verifyNoInteractions(repo);}
 @Test void rechazaInscripcionInexistente(){when(repo.buscar(10L)).thenReturn(Optional.empty());assertEquals(404,assertThrows(ResponseStatusException.class,()->service.retirarDocente(10L,5L,0)).getStatusCode().value());}
 @Test void noPierdeCambiosConcurrentes(){when(repo.buscar(10L)).thenReturn(Optional.of(row(3L,2)));assertEquals(409,assertThrows(ResponseStatusException.class,()->service.retirarDocente(10L,5L,1)).getStatusCode().value());verify(repo,never()).asignar(any(),any(),any(),anyLong());}
 @Test void retiroConservaInscripcion(){when(repo.buscar(10L)).thenReturn(Optional.of(row(3L,2)),Optional.of(row(null,3)));when(repo.asignar(10L,null,5L,2)).thenReturn(true);assertNull(service.retirarDocente(10L,5L,2).docenteId());verify(repo).evento(10L,"DOCENTE_RETIRADO",5L,3L,null);}
 @Test void asignacionSoloDocentes(){valid();when(repo.buscar(10L)).thenReturn(Optional.of(row(null,0)));when(users.buscarPorId(3L)).thenReturn(Optional.of(Usuario.builder().rol(RolUsuario.ADMIN).activo(true).build()));assertThrows(IllegalArgumentException.class,()->service.asignar(10L,3L,5L,0));verify(repo,never()).asignar(any(),any(),any(),anyLong());}
 @Test void asignaDocenteYAudita(){valid();when(repo.buscar(10L)).thenReturn(Optional.of(row(null,0)),Optional.of(row(3L,1)));when(users.buscarPorId(3L)).thenReturn(Optional.of(Usuario.builder().rol(RolUsuario.INSTRUCTOR).activo(true).build()));when(repo.asignar(10L,3L,5L,0)).thenReturn(true);assertEquals(3L,service.asignar(10L,3L,5L,0).docenteId());verify(repo).evento(10L,"DOCENTE_ASIGNADO",5L,null,3L);}

 @Test void editarGuardaAnteriorYPosterior(){valid();var anterior=row(3L,0);var posterior=new InscripcionAdministrativa(10L,1L,"Ejecutivo",2L,"Programa",null,"REGISTRADA",null,null,1);
  anterior=new InscripcionAdministrativa(10L,1L,"Ejecutivo",4L,"Otro",null,"REGISTRADA",3L,null,0);
  when(repo.buscar(10L)).thenReturn(Optional.of(anterior),Optional.of(posterior));when(repo.editar(10L,1L,2L,0)).thenReturn(true);
  assertEquals(posterior,service.editar(10L,1L,2L,5L,0));verify(repo).cambio(10L,"EDITADA",5L,anterior,posterior);
 }
 @Test void edicionSinCambiosNoGeneraEvento(){valid();when(repo.buscar(10L)).thenReturn(Optional.of(row(null,0)));service.editar(10L,1L,2L,5L,0);verify(repo,never()).editar(any(),any(),any(),anyLong());verify(repo,never()).cambio(any(),any(),any(),any(),any());}
 @Test void edicionDuplicadaEsConflicto(){valid();var anterior=new InscripcionAdministrativa(10L,1L,"Ejecutivo",4L,"Otro",null,"REGISTRADA",null,null,0);when(repo.buscar(10L)).thenReturn(Optional.of(anterior));when(repo.editar(10L,1L,2L,0)).thenThrow(new org.springframework.dao.DuplicateKeyException("duplicado"));assertEquals(409,assertThrows(ResponseStatusException.class,()->service.editar(10L,1L,2L,5L,0)).getStatusCode().value());verify(repo,never()).cambio(any(),any(),any(),any(),any());}
 @Test void edicionConVersionAntiguaNoSobrescribe(){when(repo.buscar(10L)).thenReturn(Optional.of(row(null,1)));assertEquals(409,assertThrows(ResponseStatusException.class,()->service.editar(10L,1L,2L,5L,0)).getStatusCode().value());verify(repo,never()).editar(any(),any(),any(),anyLong());}
 @Test void eliminacionConservaHistorial(){var anterior=row(3L,2);when(repo.buscar(10L)).thenReturn(Optional.of(anterior));when(repo.eliminar(10L,2)).thenReturn(true);service.eliminar(10L,5L,2);verify(repo).cambio(10L,"ELIMINADA",5L,anterior,null);}
 @Test void eliminacionConVersionAntiguaNoBorra(){when(repo.buscar(10L)).thenReturn(Optional.of(row(null,2)));assertEquals(409,assertThrows(ResponseStatusException.class,()->service.eliminar(10L,5L,1)).getStatusCode().value());verify(repo,never()).eliminar(any(),anyLong());}
 @Test void eliminacionConcurrenteNoRegistraExito(){when(repo.buscar(10L)).thenReturn(Optional.of(row(null,2)));when(repo.eliminar(10L,2)).thenReturn(false);assertEquals(409,assertThrows(ResponseStatusException.class,()->service.eliminar(10L,5L,2)).getStatusCode().value());verify(repo,never()).cambio(any(),any(),any(),any(),any());}
}
