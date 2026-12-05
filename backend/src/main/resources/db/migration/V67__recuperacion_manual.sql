CREATE TABLE recuperacion_manual (
 referencia UUID PRIMARY KEY,
 nombre VARCHAR(150) NOT NULL,
 email VARCHAR(150) NOT NULL,
 telefono VARCHAR(30) NOT NULL,
 estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE' CHECK(estado IN ('PENDIENTE','AUTORIZADA','RECHAZADA')),
 creada TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
 resuelta TIMESTAMPTZ,
 responsable BIGINT REFERENCES usuario(id_user),
 verificacion VARCHAR(1000),
 id_recuperacion BIGINT REFERENCES recuperacion_cuenta(id_recuperacion)
);
CREATE INDEX idx_recuperacion_manual_pendientes ON recuperacion_manual(estado,creada);
DO $$ BEGIN
 IF EXISTS(SELECT 1 FROM pg_roles WHERE rolname='lysandri_app') THEN
  GRANT SELECT,INSERT,UPDATE ON recuperacion_manual TO lysandri_app;
 END IF;
END $$;
