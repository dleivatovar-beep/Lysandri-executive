package com.lysandri.application.service;

import com.lysandri.domain.model.DocumentoChunk;
import com.lysandri.domain.ports.out.DocumentoRepositoryPort;
import java.math.BigDecimal;
import java.util.*;

/** Consultas de datos explícitos en tablas subidas. Lo no reconocido sigue por RAG. */
final class ConsultaTablaDocumental {
    record Respuesta(String texto, List<DocumentoChunk> fuentes) {}
    private record Fila(String nombre, BigDecimal precio, String moneda, String horas, String modalidad, String requisito) {}

    static Respuesta buscar(String pregunta, List<DocumentoChunk> recuperados, DocumentoRepositoryPort documentos) {
        String q = RespuestaBreve.normalizar(pregunta);
        if (q.matches(".*\\b(aprender[a-z]*|modulos?|temarios?|descuentos?|becas?|docentes?|fechas?|certific[a-z]*|pago|garanti[a-z]*|experiencia|recomiend[a-z]*|mejor|diferencia|presupuesto)\\b.*")) return null;
        boolean precio = q.matches(".*\\b(precios?|cuestan?|valen?|costo|barat[a-z]*|economic[a-z]*)\\b.*");
        boolean horas = q.matches(".*\\b(duracion|dura|horas|tiempo)\\b.*");
        boolean requisitos = q.matches(".*\\b(requisitos?)\\b.*");
        boolean modalidad = q.matches(".*\\b(modalidad|virtual|ritmo|presencial)\\b.*");
        if (!precio && !horas && !requisitos && !modalidad) return null;
        var candidatos = recuperados.stream().filter(c -> c.getIdPrograma() == null && c.getIdDocumento() != null
                && c.getContenido().contains("Programa:") && c.getContenido().contains("Precio (")
                && c.getMetadata() != null && "VIGENTE".equals(c.getMetadata().get("estado")))
                .filter(c -> contiene(q, RespuestaBreve.normalizar(String.valueOf(c.getMetadata().get("titulo")))))
                .map(DocumentoChunk::getIdDocumento).distinct().toList();
        if (candidatos.size() != 1) return null;
        var inicial = recuperados.stream().filter(c -> candidatos.get(0).equals(c.getIdDocumento())).findFirst().orElseThrow();
        String titulo = String.valueOf(inicial.getMetadata().get("titulo"));
        // Se carga el documento completo: un mínimo no puede calcularse sobre una muestra de filas.
        var fuentes = documentos.buscarPorTitulo(titulo, 128);
        if (fuentes.isEmpty() || fuentes.size() == 128 || fuentes.stream().anyMatch(c ->
                !candidatos.get(0).equals(c.getIdDocumento()) || c.getMetadata() == null
                || !"VIGENTE".equals(c.getMetadata().get("estado")))) return null;
        List<Fila> filas = new ArrayList<>();
        for (var fuente : fuentes) for (String linea : fuente.getContenido().split("\\R")) {
            if (!linea.contains("Programa:")) continue;
            Map<String,String> celdas = new LinkedHashMap<>();
            for (String celda : linea.split("\\|")) {
                int corte = celda.indexOf(':');
                if (corte > 0) {
                    String clave = RespuestaBreve.normalizar(celda.substring(0, corte));
                    if (celdas.putIfAbsent(clave, celda.substring(corte + 1).strip()) != null) return null;
                }
            }
            String nombre = celdas.get("programa");
            String moneda = celdas.containsKey("precio usd") ? "USD" : celdas.containsKey("precio pen") ? "PEN" : null;
            if (nombre == null || nombre.isBlank() || moneda == null) return null;
            String importe = celdas.get("precio " + moneda.toLowerCase(Locale.ROOT));
            if (!importe.matches("[0-9]+(?:\\.[0-9]{1,2})?")) return null;
            if (filas.stream().anyMatch(f -> RespuestaBreve.normalizar(f.nombre()).equals(RespuestaBreve.normalizar(nombre)))) return null;
            filas.add(new Fila(nombre, new BigDecimal(importe), moneda, celdas.get("duracion h"), celdas.get("modalidad"), celdas.get("requisito")));
        }
        if (filas.isEmpty()) return null;
        String restantes = q.replace(RespuestaBreve.normalizar(titulo), "");
        for (Fila fila : filas) restantes = restantes.replace(RespuestaBreve.normalizar(fila.nombre()), "");
        if (restantes.matches(".*[0-9].*") || restantes.matches(".*\\b(soles|pen|euros|eur|gratis|gratuito|intereses|cuotas|trabajar|empleo|salario|profesor|inicio|online|vivo|comparar.*ventajas)\\b.*")) return null;
        Set<String> palabrasAdmitidas = Set.of(("a al de del el la los las un una unos unas en segun sobre por para con "
                + "y e o que cual cuales cuanto cuantos cuantas son es se su sus me mi tu tus te tiene tienen "
                + "curso cursos programa programas precio precios cuesta cuestan vale valen costo duracion dura "
                + "horas tiempo requisito requisitos modalidad virtual presencial ritmo menos mas menor mayor "
                + "barato baratos barata baratas caro caros economico economicos economica economicas "
                + "compara comparar comparame comparacion dame dime dices mostrar muestra ver quiero saber "
                + "puedes podrias porfavor favor ayuda ayudas listado lista todos todas usd dolares").split(" "));
        if (Arrays.stream(restantes.strip().split(" +")).filter(p -> !p.isBlank()).anyMatch(p -> !palabrasAdmitidas.contains(p))) return null;
        boolean minimo = q.matches(".*(cuesta menos|cuestan menos|mas barato|mas economico|menor precio).*");
        boolean maximo = q.matches(".*(mas caro|mayor precio).*");
        if (minimo && maximo) return null;
        var elegidas = filas.stream().filter(f -> contiene(q, RespuestaBreve.normalizar(f.nombre()))).toList();
        if (elegidas.isEmpty() && !minimo && !maximo) return null;
        if (elegidas.isEmpty()) elegidas = List.copyOf(filas);
        if (q.contains("compara") && elegidas.size() < 2) return null;
        if (modalidad) {
            String filtro = q.contains("a mi ritmo") || q.contains("a tu ritmo") ? "a tu ritmo" : q.contains("presencial") ? "presencial" : q.contains("virtual") ? "virtual" : null;
            if (filtro != null) {
                if (elegidas.stream().anyMatch(f -> f.modalidad() == null)) return null;
                elegidas = elegidas.stream().filter(f -> RespuestaBreve.normalizar(f.modalidad()).contains(filtro)).toList();
            }
        }
        if (elegidas.isEmpty()) return null;
        if (minimo || maximo) {
            if (elegidas.stream().map(Fila::moneda).distinct().count() != 1) return null;
            BigDecimal extremo = elegidas.stream().map(Fila::precio).reduce((a,b) -> minimo ? a.min(b) : a.max(b)).orElseThrow();
            elegidas = elegidas.stream().filter(f -> f.precio().compareTo(extremo) == 0).toList();
        }
        List<String> lineas = new ArrayList<>();
        for (Fila fila : elegidas) {
            List<String> datos = new ArrayList<>();
            if (precio) datos.add(fila.moneda() + " " + fila.precio().stripTrailingZeros().toPlainString());
            if (horas) {
                if (fila.horas() == null || !fila.horas().matches("[0-9]+")) return null;
                datos.add(fila.horas() + " horas");
            }
            if (modalidad) { if (fila.modalidad() == null) return null; datos.add(fila.modalidad()); }
            if (requisitos) { if (fila.requisito() == null) return null; datos.add("Requisito: " + fila.requisito()); }
            lineas.add(fila.nombre() + ": " + String.join(". ", datos) + ".");
        }
        return new Respuesta(String.join("\n", lineas), List.copyOf(fuentes));
    }
    private static boolean contiene(String texto, String termino) {
        return !termino.isBlank() && (" " + texto + " ").contains(" " + termino + " ");
    }
}
