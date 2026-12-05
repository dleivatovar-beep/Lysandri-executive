CREATE TABLE configuracion_operacion (
 clave VARCHAR(60) PRIMARY KEY, valor JSONB NOT NULL, actualizado TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
INSERT INTO configuracion_operacion(clave,valor) VALUES
('contacto','{"marca":"Lysandri Executive","responsable":"Lisandro Rolando Gomez Baldeon","correo":"lysandriideaslab@gmail.com","whatsapp":"51954111044","fuente":"Solicitud de datos.pdf - comentarios"}'),
('cuentas_recibidas','[{"banco":"BCP","cuenta":"355-38314750-0-04","titular":"Lisandro Rolando Gomez Baldeon","moneda":null,"cci":null,"habilitada":false},{"banco":"Interbank","cuenta":"512-3100675547","cci":"003-512-013100675547-17","titular":"Lisandro Rolando Gomez Baldeon","moneda":null,"habilitada":false},{"banco":"Interbank","cuenta":"488-3421127895","cci":"003-488-013421127895-44","titular":"Lisandro Rolando Gomez Baldeon","moneda":"USD","habilitada":true}]'),
('pendientes','["Aprobación de precios, sílabos y condiciones comerciales","Moneda y CCI de BCP; moneda de cuenta Interbank 512","Número de pago Yape y Plin","Selección y credenciales de pasarela definitiva","Acceso técnico y correspondencia de cursos Moodle","Configuración SMTP del correo institucional","Personal y dominios autorizados","Datos fiscales y proveedor de comprobantes electrónicos"]');
CREATE TABLE archivo_preparacion_operacion (
 tipo VARCHAR(30) NOT NULL, identificador BIGINT NOT NULL, datos JSONB NOT NULL,
 archivado TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, PRIMARY KEY(tipo,identificador)
);
INSERT INTO archivo_preparacion_operacion(tipo,identificador,datos)
 SELECT 'usuario',id_user,jsonb_build_object('activo',activo,'bloqueado_admin',bloqueado_admin)
 FROM usuario WHERE lower(email) LIKE '%@example.test' OR lower(email) LIKE '%@example.com' OR lower(email) LIKE '%@example.org'
 ON CONFLICT DO NOTHING;
UPDATE usuario SET activo=false,bloqueado_admin=true WHERE id_user IN(SELECT identificador FROM archivo_preparacion_operacion WHERE tipo='usuario');
INSERT INTO archivo_preparacion_operacion(tipo,identificador,datos)
 SELECT 'documento',id_documento,jsonb_build_object('activo',activo) FROM documento WHERE lower(titulo) IN('catálogo de prueba','catalogo de prueba')
 ON CONFLICT DO NOTHING;
UPDATE documento SET activo=false WHERE id_documento IN(SELECT identificador FROM archivo_preparacion_operacion WHERE tipo='documento');
GRANT SELECT ON configuracion_operacion TO lysandri_app;
