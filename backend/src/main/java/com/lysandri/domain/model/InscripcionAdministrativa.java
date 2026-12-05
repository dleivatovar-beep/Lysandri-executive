package com.lysandri.domain.model;
import java.time.OffsetDateTime;
public record InscripcionAdministrativa(Long id,Long usuarioId,String nombreEstudiante,Long programaId,String tituloPrograma,OffsetDateTime fechaInscripcion,String estado,Long docenteId,String nombreDocente,long revision) {}
