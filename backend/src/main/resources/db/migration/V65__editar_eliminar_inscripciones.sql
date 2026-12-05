-- Baja lógica para preservar el historial administrativo y permitir una inscripción posterior.
ALTER TABLE inscripciones ADD COLUMN eliminado_en TIMESTAMPTZ;
ALTER TABLE inscripciones DROP CONSTRAINT uq_inscripcion_usuario_programa;
CREATE UNIQUE INDEX uq_inscripcion_activa_usuario_programa ON inscripciones(id_user,id_programa) WHERE eliminado_en IS NULL;
ALTER TABLE inscripcion_evento ADD COLUMN datos_anteriores JSONB;
ALTER TABLE inscripcion_evento ADD COLUMN datos_nuevos JSONB;
ALTER TABLE inscripcion_evento DROP CONSTRAINT inscripcion_evento_accion_check;
ALTER TABLE inscripcion_evento ADD CONSTRAINT inscripcion_evento_accion_check CHECK(accion IN ('REGISTRADA','DOCENTE_ASIGNADO','DOCENTE_RETIRADO','EDITADA','ELIMINADA'));
