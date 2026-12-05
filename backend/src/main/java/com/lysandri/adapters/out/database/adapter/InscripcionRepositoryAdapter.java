package com.lysandri.adapters.out.database.adapter;
import com.lysandri.domain.model.InscripcionAdministrativa;
import com.lysandri.domain.ports.out.InscripcionRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.*;
import org.springframework.stereotype.Repository;
import java.time.OffsetDateTime;
import java.util.*;
@Repository @RequiredArgsConstructor
public class InscripcionRepositoryAdapter implements InscripcionRepositoryPort {
 private final JdbcTemplate jdbc;
 private final com.fasterxml.jackson.databind.ObjectMapper mapper;
 private static final String SELECT="""
 SELECT i.id_inscripcion,i.id_user,concat_ws(' ',u.nombres,u.apellidos) nombre_estudiante,
 i.id_programa,p.titulo,i.fecha_inscripcion,coalesce(i.estatus,'REGISTRADA') estado,
 i.id_docente,CASE WHEN d.id_user IS NULL THEN NULL ELSE concat_ws(' ',d.nombres,d.apellidos) END nombre_docente,i.revision
 FROM inscripciones i JOIN usuario u ON u.id_user=i.id_user JOIN programa p ON p.id_programa=i.id_programa
 LEFT JOIN usuario d ON d.id_user=i.id_docente
 """;
 private static final RowMapper<InscripcionAdministrativa> FILA=(r,n)->new InscripcionAdministrativa(r.getLong("id_inscripcion"),r.getLong("id_user"),r.getString("nombre_estudiante"),r.getLong("id_programa"),r.getString("titulo"),r.getObject("fecha_inscripcion",OffsetDateTime.class),r.getString("estado"),r.getObject("id_docente",Long.class),r.getString("nombre_docente"),r.getLong("revision"));
 public List<InscripcionAdministrativa> listar(){return jdbc.query(SELECT+" WHERE i.eliminado_en IS NULL ORDER BY i.fecha_inscripcion DESC,i.id_inscripcion DESC",FILA);}
 public Optional<InscripcionAdministrativa> buscar(Long id){return jdbc.query(SELECT+" WHERE i.eliminado_en IS NULL AND i.id_inscripcion=?",FILA,id).stream().findFirst();}
 public Optional<InscripcionAdministrativa> crear(Long usuario,Long programa){
  var ids=jdbc.query("INSERT INTO inscripciones(id_user,id_programa,estatus) VALUES(?,?,'REGISTRADA') ON CONFLICT(id_user,id_programa) WHERE eliminado_en IS NULL DO NOTHING RETURNING id_inscripcion",(r,n)->r.getLong(1),usuario,programa);
  return ids.isEmpty()?Optional.empty():buscar(ids.get(0));
 }
 public boolean asignar(Long id,Long docente,Long actor,long revision){return jdbc.update("UPDATE inscripciones SET id_docente=?,docente_asignado_por=?,docente_asignado_en=CASE WHEN CAST(? AS BIGINT) IS NULL THEN NULL ELSE CURRENT_TIMESTAMP END,revision=revision+1 WHERE id_inscripcion=? AND revision=? AND eliminado_en IS NULL",docente,actor,docente,id,revision)==1;}
 public boolean editar(Long id,Long usuario,Long programa,long revision){
  return jdbc.update("UPDATE inscripciones SET id_user=?, id_docente=CASE WHEN id_programa=? THEN id_docente ELSE NULL END, docente_asignado_por=CASE WHEN id_programa=? THEN docente_asignado_por ELSE NULL END, docente_asignado_en=CASE WHEN id_programa=? THEN docente_asignado_en ELSE NULL END,id_programa=?,revision=revision+1 WHERE id_inscripcion=? AND revision=? AND eliminado_en IS NULL",usuario,programa,programa,programa,programa,id,revision)==1;
 }
 public boolean eliminar(Long id,long revision){return jdbc.update("UPDATE inscripciones SET eliminado_en=CURRENT_TIMESTAMP,revision=revision+1 WHERE id_inscripcion=? AND revision=? AND eliminado_en IS NULL",id,revision)==1;}
 public void cambio(Long id,String accion,Long actor,InscripcionAdministrativa anterior,InscripcionAdministrativa posterior){
  try {jdbc.update("INSERT INTO inscripcion_evento(id_inscripcion,accion,id_operador,datos_anteriores,datos_nuevos) VALUES(?,?,?,CAST(? AS JSONB),CAST(? AS JSONB))",id,accion,actor,mapper.writeValueAsString(anterior),mapper.writeValueAsString(posterior));}
  catch(com.fasterxml.jackson.core.JsonProcessingException ex){throw new IllegalStateException("No se pudo guardar el historial de la inscripción.",ex);}
 }
 public void evento(Long id,String accion,Long actor,Long anterior,Long nuevo){jdbc.update("INSERT INTO inscripcion_evento(id_inscripcion,accion,id_operador,docente_anterior,docente_nuevo) VALUES(?,?,?,?,?)",id,accion,actor,anterior,nuevo);}
}
