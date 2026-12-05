package com.lysandri.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.OffsetDateTime;

public record SolicitudSoporte(Long id, String referencia, Long idUsuario, Categoria categoria, String area,
        Estado estado, String nombre, String email, String telefono, String mensaje, String respuesta,
        @JsonIgnore String seguimientoHash, OffsetDateTime creada, OffsetDateTime actualizada, long version) {
    public enum Categoria { INSCRIPCION, PAGO, ACCESO, AULA_VIRTUAL, CERTIFICADO, RECLAMO, GENERAL }
    public enum Estado { PENDIENTE, EN_ATENCION, RESUELTA, CERRADA }
}
