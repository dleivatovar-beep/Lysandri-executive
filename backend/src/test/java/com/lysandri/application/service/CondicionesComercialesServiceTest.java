package com.lysandri.application.service;
import com.lysandri.domain.model.Programa;
import com.lysandri.domain.ports.out.ProgramRepositoryPort;
import com.lysandri.domain.ports.in.ChatRagUseCase.ChatRagCommand;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class CondicionesComercialesServiceTest {
 private final ProgramRepositoryPort repo=mock(ProgramRepositoryPort.class);
 private final CondicionesComercialesService servicio=new CondicionesComercialesService(repo);
 private Programa curso(boolean aprobado){return Programa.builder().idPrograma(1L).titulo("FinOps Empresarial").activo(true).precioAprobado(aprobado).precio(new BigDecimal("89.00")).moneda("USD").build();}
 private ChatRagCommand pregunta(String q){return new ChatRagCommand(q,"qa",null,null);}
 @Test void noPublicaPreciosDeDemostracion(){when(repo.listarTodos()).thenReturn(List.of(curso(false)));var r=servicio.responder(pregunta("Cuánto cuestan los cursos?"));assertNotNull(r);assertFalse(r.respuesta().contains("89"));assertFalse(r.fuentes().toString().contains("89"));assertTrue(r.respuesta().contains("consulta el precio"));}
 @Test void publicaSoloImportesAprobados(){when(repo.listarTodos()).thenReturn(List.of(curso(true)));assertTrue(servicio.responder(pregunta("Qué precio tiene FinOps?")).respuesta().contains("USD 89.00"));}
 @Test void noInterfiereConPreguntasDelContenido(){assertNull(servicio.responder(pregunta("Qué aprenderé en FinOps?")));verifyNoInteractions(repo);}
 @Test void noInterfiereConPreciosWebAjenosAlCatalogo(){when(repo.listarTodos()).thenReturn(List.of(curso(false)));assertNull(servicio.responder(pregunta("Cuánto cuesta una consola de videojuegos?")));}
 @Test void noOfrecePromocionesInventadas(){when(repo.listarTodos()).thenReturn(List.of(curso(true)));var r=servicio.responder(pregunta("Hay descuentos en los cursos?"));assertTrue(r.respuesta().contains("autorizados"));assertFalse(r.respuesta().contains("10%"));}
}
