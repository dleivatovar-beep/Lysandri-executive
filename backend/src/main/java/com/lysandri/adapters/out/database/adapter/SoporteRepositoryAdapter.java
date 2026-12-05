package com.lysandri.adapters.out.database.adapter;
import com.lysandri.domain.model.SolicitudSoporte;
import com.lysandri.domain.ports.out.SoporteRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.time.OffsetDateTime;
import java.util.*;
@Repository @RequiredArgsConstructor
public class SoporteRepositoryAdapter implements SoporteRepositoryPort {
    private final JdbcTemplate jdbc;
    private static final RowMapper<SolicitudSoporte> FILA=(r,i)->new SolicitudSoporte(
        r.getLong("id"),r.getString("referencia"),r.getObject("id_usuario",Long.class),
        SolicitudSoporte.Categoria.valueOf(r.getString("categoria")),r.getString("area"),
        SolicitudSoporte.Estado.valueOf(r.getString("estado")),r.getString("nombre"),r.getString("email"),
        r.getString("telefono"),r.getString("mensaje"),r.getString("respuesta"),r.getString("seguimiento_hash"),
        r.getObject("creada",OffsetDateTime.class),r.getObject("actualizada",OffsetDateTime.class),r.getLong("version"));
    public SolicitudSoporte crear(SolicitudSoporte s) {
        return jdbc.queryForObject("""
            INSERT INTO solicitud_soporte(referencia,id_usuario,categoria,area,estado,nombre,email,telefono,mensaje,seguimiento_hash)
            VALUES(?,?,?,?,?,?,?,?,?,?) RETURNING *
            """,FILA,s.referencia(),s.idUsuario(),s.categoria().name(),s.area(),s.estado().name(),s.nombre(),s.email(),s.telefono(),s.mensaje(),s.seguimientoHash());
    }
    public Optional<SolicitudSoporte> buscar(String ref) { return jdbc.query("SELECT * FROM solicitud_soporte WHERE referencia=?",FILA,ref).stream().findFirst(); }
    public List<SolicitudSoporte> porUsuario(Long id) { return jdbc.query("SELECT * FROM solicitud_soporte WHERE id_usuario=? ORDER BY creada DESC LIMIT 50",FILA,id); }
    public List<SolicitudSoporte> listar() { return jdbc.query("SELECT * FROM solicitud_soporte ORDER BY creada DESC LIMIT 500",FILA); }
    public boolean actualizar(Long id,SolicitudSoporte.Estado estado,String respuesta,Long responsable,long version) {
        return jdbc.update("UPDATE solicitud_soporte SET estado=?,respuesta=?,responsable_id=?,actualizada=CURRENT_TIMESTAMP,version=version+1 WHERE id=? AND version=?",
            estado.name(),respuesta,responsable,id,version)==1;
    }
}
