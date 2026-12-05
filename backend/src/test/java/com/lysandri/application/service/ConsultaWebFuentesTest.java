package com.lysandri.application.service;
import com.lysandri.domain.ports.out.WebSearchPort.Resultado;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class ConsultaWebFuentesTest {
 @org.junit.jupiter.params.ParameterizedTest
 @org.junit.jupiter.params.provider.ValueSource(strings = {"{\"respuesta\":\"Dato\",\"fuentes\":[9]}", "{\"respuesta\":\"Dato\",\"fuentes\":[1.5]}", "{\"respuesta\":\"Dato\",\"fuentes\":[]}", "{\"respuesta\":\"\",\"fuentes\":[]}"})
 void respuestaEstructuradaNoAceptaFuentesInexistentesNiAusenciaDeEvidencia(String contenido) {
  var web = org.mockito.Mockito.mock(com.lysandri.domain.ports.out.WebSearchPort.class);
  var modelo = org.mockito.Mockito.mock(com.lysandri.domain.ports.out.LlmClientPort.class);
  org.mockito.Mockito.when(web.buscar("pregunta general")).thenReturn(List.of(new Resultado("Fuente", "https://ejemplo.test/a", "Dato.")));
  org.mockito.Mockito.when(modelo.completarChat(org.mockito.ArgumentMatchers.anyString(),org.mockito.ArgumentMatchers.anyString(),org.mockito.ArgumentMatchers.eq(0.0),org.mockito.ArgumentMatchers.eq(256),org.mockito.ArgumentMatchers.anyMap()))
    .thenReturn(new com.lysandri.domain.ports.out.LlmClientPort.LlmCompletion(contenido,0,0,0));
  assertNull(ConsultaWeb.responder("pregunta general",web,modelo));
 }
 @Test void modoBreveSoloReconocePreguntasDeIdentidadSimples() {
  assertEquals("ada lovelace", ConsultaWeb.entidadBreve("Quién es Ada Lovelace?"));
  assertNull(ConsultaWeb.entidadBreve("Quién es Ada Lovelace y qué aportó a la informática?"));
  assertNull(ConsultaWeb.entidadBreve("qué es Metodologías Ágiles?"));
 }
 @Test void identidadSimpleUsaDosFuentesCoincidentesYConservaLasCitas() {
  var web = org.mockito.Mockito.mock(com.lysandri.domain.ports.out.WebSearchPort.class);
  var modelo = org.mockito.Mockito.mock(com.lysandri.domain.ports.out.LlmClientPort.class);
  org.mockito.Mockito.when(web.buscar("quien es Ada Lovelace?")).thenReturn(List.of(
    new Resultado("Ada Lovelace", "https://ejemplo.test/uno", "Ada Lovelace fue matemática."),
    new Resultado("Ada Lovelace biografía", "https://ejemplo.test/dos", "Ada Lovelace fue escritora."),
    new Resultado("Ada Lovelace noticias", "https://ejemplo.test/tres", "Noticia extensa.")));
  org.mockito.Mockito.when(modelo.completarChat(org.mockito.ArgumentMatchers.anyString(),org.mockito.ArgumentMatchers.argThat(texto ->
    texto.contains("https://ejemplo.test/uno") && texto.contains("https://ejemplo.test/dos") && !texto.contains("https://ejemplo.test/tres")),
    org.mockito.ArgumentMatchers.eq(0.0),org.mockito.ArgumentMatchers.eq(256),org.mockito.ArgumentMatchers.anyMap()))
    .thenReturn(new com.lysandri.domain.ports.out.LlmClientPort.LlmCompletion("{\"respuesta\":\"Ada Lovelace fue matemática y escritora.\",\"fuentes\":[1,2]}",10,5,15));
  var r=ConsultaWeb.responder("quien es Ada Lovelace?",web,modelo);
  assertNotNull(r);
  assertEquals(2,r.citas().size());
  assertEquals("https://ejemplo.test/dos",r.citas().get(1).url());
 }
 @Test void temaBreveConservaElTemaYNoMezclaConsultasCompuestas() {
  assertEquals("harry potter",ConsultaWeb.temaBreve("cuántas películas tiene Harry Potter?"));
  assertEquals("gta 6",ConsultaWeb.temaBreve("cuando sale gta 6?"));
  assertEquals("scrum",ConsultaWeb.temaBreve("qué es Scrum?"));
  assertNull(ConsultaWeb.temaBreve("qué es Scrum y cuánto cuesta el curso?"));
 }
 @Test void lasPreguntasSobreArchivosAdministrativosNoSeEnvianALaWeb() {
  assertFalse(ConsultaWeb.permite("según el archivo de mi empresa, cuánto cuesta el programa?",null));
  assertFalse(ConsultaWeb.permite("qué dice el Catálogo de prueba?",null));
 }
 @Test void unaCantidadConcordanteSeRespondeSinInventarNiRedactarUnaLista() {
  var web=org.mockito.Mockito.mock(com.lysandri.domain.ports.out.WebSearchPort.class);
  var modelo=org.mockito.Mockito.mock(com.lysandri.domain.ports.out.LlmClientPort.class);
  org.mockito.Mockito.when(web.buscar("cuantas peliculas tiene Serie Prueba")).thenReturn(List.of(
   new Resultado("Serie Prueba", "https://fuente-a.test/serie", "La saga Serie Prueba tiene 6 películas."),
   new Resultado("Serie Prueba películas", "https://fuente-b.test/serie", "La serie reúne 6 películas.")));
  var r=ConsultaWeb.responder("cuantas peliculas tiene Serie Prueba",web,modelo);
  assertEquals("La serie tiene 6 películas.",r.texto());
  assertEquals(2,r.citas().size());org.mockito.Mockito.verifyNoInteractions(modelo);
 }
 @Test void losTotalesDeDistintoAlcanceSeDejanAlModeloConSusFuentes() {
  var web=org.mockito.Mockito.mock(com.lysandri.domain.ports.out.WebSearchPort.class);
  var modelo=org.mockito.Mockito.mock(com.lysandri.domain.ports.out.LlmClientPort.class);
  org.mockito.Mockito.when(web.buscar("cuantas peliculas tiene Serie Prueba")).thenReturn(List.of(
   new Resultado("Serie Prueba", "https://fuente-a.test/serie", "La saga tiene 6 películas; el universo incluye 9 películas."),
   new Resultado("Serie Prueba películas", "https://fuente-b.test/serie", "La serie tiene 6 películas.")));
  org.mockito.Mockito.when(modelo.completarChat(org.mockito.ArgumentMatchers.anyString(),org.mockito.ArgumentMatchers.anyString(),org.mockito.ArgumentMatchers.eq(0.0),org.mockito.ArgumentMatchers.eq(256),org.mockito.ArgumentMatchers.anyMap()))
    .thenReturn(new com.lysandri.domain.ports.out.LlmClientPort.LlmCompletion("{\"respuesta\":\"Son seis en la serie y nueve al incluir las derivadas.\",\"fuentes\":[1,2]}",10,5,15));
  assertTrue(ConsultaWeb.responder("cuantas peliculas tiene Serie Prueba",web,modelo).texto().contains("derivadas"));
  org.mockito.Mockito.verify(modelo).completarChat(org.mockito.ArgumentMatchers.anyString(),org.mockito.ArgumentMatchers.anyString(),org.mockito.ArgumentMatchers.eq(0.0),org.mockito.ArgumentMatchers.eq(256),org.mockito.ArgumentMatchers.anyMap());
 }
 @Test void unaPreguntaDeCantidadNoMuestraUnaEnumeracionIncompleta() {
  assertEquals("Hay 6 películas de la serie Prueba.",ConsultaWeb.ajustarCantidad("cuántas películas tiene Serie Prueba?", "Hay 6 películas de la serie Prueba: Película uno, película do"));
  assertEquals("La saga tiene 6 películas y la franquicia 9 películas.",ConsultaWeb.ajustarCantidad("cuántas películas tiene Serie Prueba?", "La saga tiene 6 películas y la franquicia 9 películas: A, B,"));
  String detallada="Hay 6 películas: A, B, C.";
  assertEquals(detallada,ConsultaWeb.ajustarCantidad("cuántas películas tiene Serie Prueba y cuáles son?",detallada));
 }
 @Test void laRespuestaNativaConFuentesNoNecesitaOtraRedaccionLocal() {
  var web=org.mockito.Mockito.mock(com.lysandri.domain.ports.out.WebSearchPort.class);
  var modelo=org.mockito.Mockito.mock(com.lysandri.domain.ports.out.LlmClientPort.class);
  org.mockito.Mockito.when(web.buscarConRespuesta("quien es Persona Prueba?")).thenReturn(new com.lysandri.domain.ports.out.WebSearchPort.Busqueda(
   List.of(new Resultado("Persona Prueba","https://fuente.test/persona","Persona Prueba fue científica.")),
   "Persona Prueba fue una científica dedicada al estudio de computadoras. También escribió publicaciones."));
  var r=ConsultaWeb.responder("quien es Persona Prueba?",web,modelo);
  assertEquals("Persona Prueba fue una científica dedicada al estudio de computadoras.",r.texto());
  assertEquals(1,r.citas().size());org.mockito.Mockito.verifyNoInteractions(modelo);
  org.mockito.Mockito.verify(web,org.mockito.Mockito.never()).buscar(org.mockito.ArgumentMatchers.anyString());
 }
 @Test void unaRespuestaSinFuentesNoSeAceptaAunqueProvengaDelBuscador() {
  var web=org.mockito.Mockito.mock(com.lysandri.domain.ports.out.WebSearchPort.class);
  var modelo=org.mockito.Mockito.mock(com.lysandri.domain.ports.out.LlmClientPort.class);
  org.mockito.Mockito.when(web.buscarConRespuesta("pregunta")).thenReturn(new com.lysandri.domain.ports.out.WebSearchPort.Busqueda(List.of(),"La serie tiene seis películas."));
  assertNull(ConsultaWeb.responder("pregunta",web,modelo));org.mockito.Mockito.verifyNoInteractions(modelo);
 }
 @Test void respuestaEnOtroIdiomaUsaLasMismasFuentesSinVolverABuscar() {
  var web=org.mockito.Mockito.mock(com.lysandri.domain.ports.out.WebSearchPort.class);
  var modelo=org.mockito.Mockito.mock(com.lysandri.domain.ports.out.LlmClientPort.class);
  org.mockito.Mockito.when(web.buscarConRespuesta("quien es Persona Prueba?")).thenReturn(new com.lysandri.domain.ports.out.WebSearchPort.Busqueda(
   List.of(new Resultado("Persona Prueba","https://fuente.test/persona","Persona Prueba fue científica.")),"She was a computer scientist."));
  org.mockito.Mockito.when(modelo.completarChat(org.mockito.ArgumentMatchers.anyString(),org.mockito.ArgumentMatchers.anyString(),org.mockito.ArgumentMatchers.eq(0.0),org.mockito.ArgumentMatchers.eq(256),org.mockito.ArgumentMatchers.anyMap()))
   .thenReturn(new com.lysandri.domain.ports.out.LlmClientPort.LlmCompletion("{\"respuesta\":\"Persona Prueba fue científica.\",\"fuentes\":[1]}",10,5,15));
  assertEquals("Persona Prueba fue científica.",ConsultaWeb.responder("quien es Persona Prueba?",web,modelo).texto());
  org.mockito.Mockito.verify(web,org.mockito.Mockito.never()).buscar(org.mockito.ArgumentMatchers.anyString());
 }
 @Test void enlaceClaroNoDependeDeLaInterpretacionDelModelo() {
  var web = org.mockito.Mockito.mock(com.lysandri.domain.ports.out.WebSearchPort.class);
  var modelo = org.mockito.Mockito.mock(com.lysandri.domain.ports.out.LlmClientPort.class);
  String pregunta = "la cancion de mike towers de girl donde puedo escucharla";
  var cancion = new Resultado("Girl - Canción de Myke Towers | Spotify", "https://ejemplo.test/cancion", "Escucha Girl en Spotify.");
  var persona = new Resultado("Mike Towers", "https://ejemplo.test/persona", "Perfil profesional.");
  org.mockito.Mockito.when(web.buscar(pregunta)).thenReturn(List.of(cancion, persona, persona, persona));
  var respuesta = ConsultaWeb.responder(pregunta, web, modelo);
  assertNotNull(respuesta);
  assertTrue(respuesta.texto().contains(cancion.url()));
  assertEquals(cancion.url(), respuesta.citas().get(0).url());
  org.mockito.Mockito.verifyNoInteractions(modelo);
 }
 @Test void temaEspecificoPrevaleceSobrePersonasConElMismoNombre() {
  var cancion = new Resultado("Girl - Canción de Myke Towers | Spotify", "https://ejemplo.test/cancion", "Escucha Girl en Spotify.");
  var persona = new Resultado("Mike Towers", "https://ejemplo.test/persona", "Perfil profesional.");
  var otra = new Resultado("Mike Towers", "https://ejemplo.test/otra", "Perfil profesional.");
  var tercera = new Resultado("Mike Towers", "https://ejemplo.test/tercera", "Perfil profesional.");
  assertEquals(List.of(cancion), ConsultaWeb.fuentesPertinentes("la cancion de mike towers de girl donde puedo escucharla", List.of(cancion,persona,otra,tercera)));
 }
 @Test void conservaFuentesCuandoNoHayUnaCoincidenciaTematicaClara() {
  var fuentes = List.of(new Resultado("Fuente oficial", "https://ejemplo.test/a", "Dato confirmado."), new Resultado("Otra fuente", "https://ejemplo.test/b", "Dato confirmado."));
  assertEquals(fuentes, ConsultaWeb.fuentesPertinentes("quién ocupa el papado actualmente?", fuentes));
 }
 @Test void noDescartaResultadosQueCompartenTodosLosTerminos() {
  var fuentes = List.of(new Resultado("Windows y Linux", "https://ejemplo.test/a", "Comparación."), new Resultado("Linux y Windows", "https://ejemplo.test/b", "Comparación."));
  assertEquals(fuentes, ConsultaWeb.fuentesPertinentes("diferencias Windows Linux", fuentes));
 }
}
