package com.lysandri.application.service;

import com.lysandri.domain.model.DocumentoChunk;
import java.util.*;

/** Reutiliza una respuesta breve ya documentada si coincide el curso, la intención y el tema. */
final class RespuestaFaqDocumentada {
    static DocumentoChunk buscar(String pregunta, Long programa, List<DocumentoChunk> fuentes) {
        if (programa == null || pregunta.length() > 240) return null;
        String q = RespuestaBreve.normalizar(pregunta);
        if (q.matches(".*\\b(precios?|valen?|costo|horas|duracion|fechas?|docentes?|modalidad|requisitos?|certific[a-z]*|descuento|pago|garanti[a-z]*|resultados?|indicadores?|salario)\\b.*")
                || q.contains("cuanto cuesta") || q.matches(".*\\by (que|cuanto|cuando|cual)\\b.*")
                || pregunta.indexOf('?') != pregunta.lastIndexOf('?')) return null;
        boolean aplicacion = q.matches(".*\\b(ayud[a-z]*|aplic[a-z]*|practic[a-z]*)\\b.*");
        boolean aprendizaje = q.matches(".*\\b(aprender[a-z]*|conocimientos|temas)\\b.*");
        if (aplicacion == aprendizaje) return null;
        var nombre = fuentes.stream().filter(f -> programa.equals(f.getIdPrograma()) && f.getMetadata() != null)
                .map(f -> String.valueOf(f.getMetadata().get("titulo")))
                .filter(t -> t.startsWith("Preguntas frecuentes:")).findFirst()
                .map(t -> RespuestaBreve.normalizar(t.substring("Preguntas frecuentes:".length()))).orElse("");
        if (!nombre.isBlank()) q = q.replace(nombre, "");
        Set<String> comunes = Set.of("tengo","equipo","quiero","curso","programa","como","podria","puedo","para",
                "trabajo","empresa","cuesta","nosotros","nuestro","ayudarme","ayudaria","ayuda","aprenderia","aprender","aplicarlo","practicar");
        var palabras = Arrays.stream(q.split(" ")).filter(w -> w.length() >= 5 && !comunes.contains(w))
                .filter(w -> !w.matches("ayud[a-z]*|aprender[a-z]*|aplic[a-z]*"))
                .map(w -> w.substring(0,5)).collect(java.util.stream.Collectors.toSet());
        var candidatas = fuentes.stream().filter(f -> programa.equals(f.getIdPrograma()) && f.getMetadata() != null
                && String.valueOf(f.getMetadata().get("titulo")).startsWith("Preguntas frecuentes:")
                && Set.of("VIGENTE","PROPUESTA").contains(f.getMetadata().get("estado"))
                && f.getSimilitud() != null && f.getSimilitud() >= 0.60 && f.getContenido().length() <= 500)
                .filter(f -> {
                    String seccion = RespuestaBreve.normalizar(String.valueOf(f.getMetadata().get("seccion")));
                    return aplicacion ? seccion.matches(".*\\b(ayud[a-z]*|aplic[a-z]*|practic[a-z]*)\\b.*")
                            : seccion.matches(".*\\b(aprender[a-z]*|conocimientos|temas)\\b.*");
                }).filter(f -> {
                    String texto = RespuestaBreve.normalizar(f.getContenido() + " " + f.getMetadata().get("seccion"));
                    long coincide = palabras.stream().filter(texto::contains).count();
                    return !palabras.isEmpty() && coincide >= Math.max(1, (palabras.size()+1)/2);
                }).sorted(Comparator.comparingDouble(DocumentoChunk::getSimilitud).reversed()).toList();
        if (candidatas.isEmpty()) return null;
        if (candidatas.size() > 1 && candidatas.get(0).getSimilitud() - candidatas.get(1).getSimilitud() < 0.05
                && !candidatas.get(0).getContenido().equals(candidatas.get(1).getContenido())) return null;
        return candidatas.get(0);
    }
}
