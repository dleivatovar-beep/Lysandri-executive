package com.lysandri.application.service;
import com.lysandri.domain.model.DocumentoChunk;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class RespuestaFaqDocumentadaTest {
 private DocumentoChunk faq(double similitud) { return DocumentoChunk.builder().idDocumento(8L).idChunk(9L).idPrograma(4L)
  .similitud(similitud).contenido("Practicarás cómo visualizar las tareas con Kanban y mejorar el flujo del equipo.")
  .metadata(Map.of("titulo","Preguntas frecuentes: Metodologías Ágiles","seccion","Se nos acumulan las tareas, cómo me ayudaría este curso?","estado","PROPUESTA")).build(); }
 @Test void preguntaNaturalUsaUnaRespuestaYaDocumentadaDelMismoCurso() {
  var f=faq(0.65);
  assertSame(f,RespuestaFaqDocumentada.buscar("Tengo un equipo y nos cuesta organizar las tareas. Cómo podría ayudarme el curso de Metodologías Ágiles?",4L,List.of(f)));
 }
 @Test void noUsaCoincidenciasDebilesNiRespuestasDeOtroCurso() {
  assertNull(RespuestaFaqDocumentada.buscar("Cómo me ayudaría a organizar las tareas?",4L,List.of(faq(0.40))));
  assertNull(RespuestaFaqDocumentada.buscar("Cómo me ayudaría a organizar las tareas?",7L,List.of(faq(0.90))));
 }
 @Test void noOmitePrecioNiCondicionesAdicionales() {
  for(String q:List.of("Cómo me ayuda con las tareas y cuánto cuesta?","Cómo me ayuda con las tareas y qué certificado entrega?"))
   assertNull(RespuestaFaqDocumentada.buscar(q,4L,List.of(faq(0.95))));
 }
 @Test void noEligeEntreRespuestasCasiIgualesEnRelevanciaPeroDistintasEnContenido() {
  var a=faq(0.80);var b=faq(0.79);b.setContenido("Organizarás las tareas de otro modo.");
  assertNull(RespuestaFaqDocumentada.buscar("Cómo me ayudaría a organizar las tareas?",4L,List.of(a,b)));
 }
}
