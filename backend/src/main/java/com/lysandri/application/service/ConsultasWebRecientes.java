package com.lysandri.application.service;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/** Reutiliza solo respuestas públicas verificadas durante cinco minutos. */
final class ConsultasWebRecientes {
    private record Entrada(ConsultaWeb.Respuesta respuesta, long creada) {}
    private final LinkedHashMap<String, Entrada> entradas = new LinkedHashMap<>();
    private final ConcurrentHashMap<String, CompletableFuture<ConsultaWeb.Respuesta>> pendientes = new ConcurrentHashMap<>();
    private final LongSupplier reloj;
    private final long vigencia;
    private final int capacidad;

    ConsultasWebRecientes() { this(System::nanoTime, java.time.Duration.ofMinutes(5).toNanos(), 64); }
    ConsultasWebRecientes(LongSupplier reloj, long vigencia, int capacidad) {
        this.reloj = reloj;
        this.vigencia = vigencia;
        this.capacidad = capacidad;
    }

    ConsultaWeb.Respuesta consultar(String pregunta, Supplier<ConsultaWeb.Respuesta> consulta) {
        String clave = pregunta.strip().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
        var reciente = obtener(clave);
        if (reciente != null) return reutilizar(reciente);
        var solicitud = new CompletableFuture<ConsultaWeb.Respuesta>();
        var existente = pendientes.putIfAbsent(clave, solicitud);
        if (existente != null) return reutilizar(esperar(existente));
        try {
            reciente = obtener(clave);
            if (reciente != null) {
                solicitud.complete(reciente);
                return reutilizar(reciente);
            }
            var respuesta = consulta.get();
            if (respuesta != null && !respuesta.texto().isBlank() && !respuesta.citas().isEmpty()) guardar(clave, respuesta);
            solicitud.complete(respuesta);
            return respuesta;
        } catch (RuntimeException | Error error) {
            solicitud.completeExceptionally(error);
            throw error;
        } finally {
            pendientes.remove(clave, solicitud);
        }
    }

    private ConsultaWeb.Respuesta esperar(CompletableFuture<ConsultaWeb.Respuesta> pendiente) {
        try { return pendiente.join(); }
        catch (java.util.concurrent.CompletionException error) {
            if (error.getCause() instanceof RuntimeException causa) throw causa;
            throw error;
        }
    }
    private ConsultaWeb.Respuesta reutilizar(ConsultaWeb.Respuesta respuesta) {
        return respuesta == null ? null : new ConsultaWeb.Respuesta(respuesta.texto(), respuesta.citas(),
                new com.lysandri.domain.ports.out.LlmClientPort.LlmCompletion(respuesta.texto(), 0, 0, 0));
    }
    private synchronized ConsultaWeb.Respuesta obtener(String clave) {
        entradas.entrySet().removeIf(e -> reloj.getAsLong() - e.getValue().creada() >= vigencia);
        var entrada = entradas.get(clave);
        return entrada == null ? null : entrada.respuesta();
    }
    private synchronized void guardar(String clave, ConsultaWeb.Respuesta respuesta) {
        entradas.entrySet().removeIf(e -> reloj.getAsLong() - e.getValue().creada() >= vigencia);
        entradas.remove(clave);
        while (entradas.size() >= capacidad) entradas.remove(entradas.keySet().iterator().next());
        entradas.put(clave, new Entrada(respuesta, reloj.getAsLong()));
    }
}
