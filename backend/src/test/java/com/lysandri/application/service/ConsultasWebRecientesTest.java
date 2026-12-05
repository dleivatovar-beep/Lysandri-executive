package com.lysandri.application.service;

import com.lysandri.domain.ports.in.ChatRagUseCase.SourceCitation;
import com.lysandri.domain.ports.out.LlmClientPort;
import com.lysandri.exception.WebSearchUnavailableException;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;

class ConsultasWebRecientesTest {
    private ConsultaWeb.Respuesta respuesta() {
        return new ConsultaWeb.Respuesta("Respuesta verificada.", List.of(new SourceCitation(null, null,
                "Evidencia.", null, "Fuente", "Web", null, null, "https://ejemplo.test/fuente")),
                new LlmClientPort.LlmCompletion("Respuesta verificada.", 10, 5, 15));
    }
    @Test void reutilizaSoloMientrasEstaVigenteYNoCuentaTokensOtraVez() {
        var reloj = new AtomicLong();
        var cache = new ConsultasWebRecientes(reloj::get, 100, 2);
        var llamadas = new AtomicInteger();
        var primera = cache.consultar("Pregunta", () -> { llamadas.incrementAndGet(); return respuesta(); });
        var segunda = cache.consultar("  PREGUNTA  ", () -> { fail("No debe consultar otra vez"); return null; });
        assertEquals(primera.texto(), segunda.texto());
        assertEquals(primera.citas(), segunda.citas());
        assertEquals(0, segunda.uso().totalTokens());
        reloj.set(100);
        cache.consultar("Pregunta", () -> { llamadas.incrementAndGet(); return respuesta(); });
        assertEquals(2, llamadas.get());
    }
    @Test void noGuardaErroresNiResultadosVacios() {
        var cache = new ConsultasWebRecientes();
        assertThrows(WebSearchUnavailableException.class, () -> cache.consultar("Pregunta", () -> { throw new WebSearchUnavailableException("Fallo"); }));
        assertNull(cache.consultar("Pregunta", () -> null));
        assertEquals("Respuesta verificada.", cache.consultar("Pregunta", this::respuesta).texto());
    }
    @Test void limitaElNumeroDeRespuestasYSeparaPreguntas() {
        var cache = new ConsultasWebRecientes(() -> 0, 100, 2);
        cache.consultar("uno", this::respuesta);
        cache.consultar("dos", this::respuesta);
        cache.consultar("tres", this::respuesta);
        var llamadas = new AtomicInteger();
        cache.consultar("uno", () -> { llamadas.incrementAndGet(); return respuesta(); });
        assertEquals(1, llamadas.get());
    }
    @Test void solicitudesConcurrentesCompartenLaMismaConsultaVerificada() throws Exception {
        var cache = new ConsultasWebRecientes();
        var inicio = new CountDownLatch(1);
        var terminar = new CountDownLatch(1);
        var llamadas = new AtomicInteger();
        var ejecutor = Executors.newFixedThreadPool(2);
        try {
            var primera = ejecutor.submit(() -> cache.consultar("pregunta", () -> {
                llamadas.incrementAndGet(); inicio.countDown();
                try { if (!terminar.await(3, TimeUnit.SECONDS)) throw new IllegalStateException("Espera agotada"); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new IllegalStateException(e); }
                return respuesta();
            }));
            assertTrue(inicio.await(3, TimeUnit.SECONDS));
            var segunda = ejecutor.submit(() -> cache.consultar("pregunta", () -> { llamadas.incrementAndGet(); return respuesta(); }));
            terminar.countDown();
            assertEquals(primera.get(3, TimeUnit.SECONDS).texto(), segunda.get(3, TimeUnit.SECONDS).texto());
            assertEquals(1, llamadas.get());
        } finally { terminar.countDown(); ejecutor.shutdownNow(); }
    }
}
