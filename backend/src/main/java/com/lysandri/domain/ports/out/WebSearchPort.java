package com.lysandri.domain.ports.out;

import java.util.List;

public interface WebSearchPort {
    record Resultado(String titulo, String url, String texto) {}

    record Busqueda(List<Resultado> resultados, String respuesta) {}

    default Busqueda buscarConRespuesta(String pregunta) { return new Busqueda(buscar(pregunta), null); }

    boolean disponible();
    List<Resultado> buscar(String pregunta);
}
