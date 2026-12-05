-- Retira las identidades de desarrollo que usan dominios reservados, sin borrar historial.
INSERT INTO archivo_preparacion_operacion(tipo,identificador,datos)
 SELECT 'usuario',id_user,jsonb_build_object('activo',activo,'bloqueado_admin',bloqueado_admin)
 FROM usuario WHERE lower(email) LIKE '%.invalid' OR lower(email) LIKE '%.test'
 ON CONFLICT DO NOTHING;
UPDATE usuario SET activo=false,bloqueado_admin=true WHERE id_user IN(SELECT identificador FROM archivo_preparacion_operacion WHERE tipo='usuario');
