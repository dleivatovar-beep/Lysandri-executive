package com.lysandri.application.service;

import com.lysandri.domain.model.DocumentoChunk;
import com.lysandri.domain.ports.out.DocumentoRepositoryPort;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConsultaTablaDocumentalTest {
    private final DocumentoRepositoryPort repo = mock(DocumentoRepositoryPort.class);
    private DocumentoChunk fuente(String texto) {
        return DocumentoChunk.builder().idDocumento(99L).idChunk(9L).contenido(texto)
                .metadata(Map.of("titulo","Oferta de capacitación","estado","VIGENTE","seccion","Hoja Cursos")).build();
    }
    private String filas() {
        return "Programa: Gestión de equipos | Duración (h): 7 | Modalidad: Virtual a tu ritmo | Requisito: Ninguno | Precio (USD): 54\n"
                + "Programa: Redes aplicadas | Duración (h): 12 | Modalidad: Virtual en vivo | Requisito: Redes básicas | Precio (USD): 40\n"
                + "Programa: Datos para líderes | Duración (h): 9 | Modalidad: Virtual a tu ritmo | Requisito: Ninguno | Precio (USD): 99";
    }
    @Test void calculaElMinimoSoloEnLaModalidadPedidaYRespondeRequisitos() {
        var doc=fuente(filas());
        when(repo.buscarPorTitulo("Oferta de capacitación",128)).thenReturn(List.of(doc));
        var r=ConsultaTablaDocumental.buscar("Según la Oferta de capacitación, qué curso virtual a mi ritmo cuesta menos y qué requisitos tiene?",List.of(doc),repo);
        assertNotNull(r);
        assertTrue(r.texto().contains("Gestión de equipos: USD 54"));
        assertTrue(r.texto().contains("Requisito: Ninguno"));
        assertFalse(r.texto().contains("Redes aplicadas"));
        assertEquals(99L,r.fuentes().get(0).getIdDocumento());
    }
    @Test void comparaCamposExactosSinUsarNombresDelCatalogoReal() {
        var doc=fuente(filas());when(repo.buscarPorTitulo("Oferta de capacitación",128)).thenReturn(List.of(doc));
        var r=ConsultaTablaDocumental.buscar("De la Oferta de capacitación, compara el precio y duración de Gestión de equipos y Datos para líderes",List.of(doc),repo);
        assertNotNull(r);
        assertTrue(r.texto().contains("Gestión de equipos: USD 54. 7 horas"));
        assertTrue(r.texto().contains("Datos para líderes: USD 99. 9 horas"));
    }
    @Test void consultaTodasLasFilasYLeeLosCambiosDelArchivo() {
        var inicial=fuente(filas().split("\n")[0]);var completo=fuente(filas());
        when(repo.buscarPorTitulo("Oferta de capacitación",128)).thenReturn(List.of(completo));
        var q="Según la Oferta de capacitación, cuál es el curso de menor precio?";
        assertTrue(ConsultaTablaDocumental.buscar(q,List.of(inicial),repo).texto().contains("Redes aplicadas: USD 40"));
        when(repo.buscarPorTitulo("Oferta de capacitación",128)).thenReturn(List.of(fuente(filas().replace("Precio (USD): 40","Precio (USD): 80"))));
        assertTrue(ConsultaTablaDocumental.buscar(q,List.of(inicial),repo).texto().contains("Gestión de equipos: USD 54"));
    }
    @Test void noInventaCondicionesNiResuelveFiltrosQueNoEntiende() {
        var doc=fuente(filas());
        for(String q:List.of("Oferta de capacitación, cuánto cuesta Gestión de equipos y qué certificado entrega?",
                "Oferta de capacitación, recomiéndame el mejor curso según mi experiencia"))
            assertNull(ConsultaTablaDocumental.buscar(q,List.of(doc),repo));
        verifyNoInteractions(repo);
    }
    @Test void unaCondicionAdicionalDesconocidaNoSeOmiteParaResponderMasRapido() {
        var doc=fuente(filas());when(repo.buscarPorTitulo("Oferta de capacitación",128)).thenReturn(List.of(doc));
        assertNull(ConsultaTablaDocumental.buscar("Oferta de capacitación, cuánto cuesta Gestión de equipos y si reembolsa",List.of(doc),repo));
        assertNull(ConsultaTablaDocumental.buscar("Oferta de capacitación, qué curso cuesta menos sin requisitos",List.of(doc),repo));
    }
    @Test void noComparaMonedasDistintasNiDocumentosDuplicados() {
        var doc=fuente(filas().replace("Precio (USD): 40","Precio (PEN): 40"));
        when(repo.buscarPorTitulo("Oferta de capacitación",128)).thenReturn(List.of(doc));
        assertNull(ConsultaTablaDocumental.buscar("Oferta de capacitación, cuál es el curso de menor precio?",List.of(doc),repo));
        var otro=fuente(filas());otro.setIdDocumento(100L);
        when(repo.buscarPorTitulo("Oferta de capacitación",128)).thenReturn(List.of(doc,otro));
        assertNull(ConsultaTablaDocumental.buscar("Oferta de capacitación, cuánto cuesta Gestión de equipos?",List.of(doc),repo));
    }
}
