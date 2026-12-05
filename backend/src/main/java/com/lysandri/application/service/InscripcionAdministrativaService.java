package com.lysandri.application.service;
import com.lysandri.domain.model.*;
import com.lysandri.domain.ports.out.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.*;
@Service @RequiredArgsConstructor
public class InscripcionAdministrativaService {
 private final InscripcionRepositoryPort inscripciones;
 private final UserRepositoryPort usuarios;
 private final ProgramRepositoryPort programas;
 @Transactional(readOnly=true) public List<InscripcionAdministrativa> listar(){return inscripciones.listar();}
 @Transactional public InscripcionAdministrativa registrar(Long usuario,Long programa,Long actor){
  estudiante(usuario);programa(programa);
  var creada=inscripciones.crear(usuario,programa).orElseThrow(()->new ResponseStatusException(HttpStatus.CONFLICT,"Esta cuenta ya tiene una inscripción en el programa."));
  inscripciones.evento(creada.id(),"REGISTRADA",actor,null,null);return creada;
 }
 @Transactional public InscripcionAdministrativa asignar(Long id,Long docente,Long actor,long revision){
  var actual=buscar(id);estudiante(actual.usuarioId());programa(actual.programaId());
  var profesor=usuario(docente);
  if(!Set.of(RolUsuario.INSTRUCTOR,RolUsuario.DOCENTE).contains(profesor.getRol()))throw new IllegalArgumentException("Selecciona una cuenta docente activa.");
  comprobarRevision(actual,revision);
  if(Objects.equals(actual.docenteId(),docente))return actual;
  if(!inscripciones.asignar(id,docente,actor,revision))conflicto();
  inscripciones.evento(id,"DOCENTE_ASIGNADO",actor,actual.docenteId(),docente);return buscar(id);
 }
 @Transactional public InscripcionAdministrativa retirarDocente(Long id,Long actor,long revision){
  var actual=buscar(id);comprobarRevision(actual,revision);
  if(actual.docenteId()==null)return actual;
  if(!inscripciones.asignar(id,null,actor,revision))conflicto();
  inscripciones.evento(id,"DOCENTE_RETIRADO",actor,actual.docenteId(),null);return buscar(id);
 }
 @Transactional public InscripcionAdministrativa editar(Long id,Long usuario,Long programa,Long actor,long revision){
  var anterior=buscar(id);comprobarRevision(anterior,revision);estudiante(usuario);programa(programa);
  if(Objects.equals(anterior.usuarioId(),usuario)&&Objects.equals(anterior.programaId(),programa))return anterior;
  try {if(!inscripciones.editar(id,usuario,programa,revision))conflicto();}
  catch(org.springframework.dao.DuplicateKeyException ex){throw new ResponseStatusException(HttpStatus.CONFLICT,"Esta cuenta ya tiene una inscripción en el programa.");}
  var posterior=buscar(id);inscripciones.cambio(id,"EDITADA",actor,anterior,posterior);return posterior;
 }
 @Transactional public void eliminar(Long id,Long actor,long revision){
  var anterior=buscar(id);comprobarRevision(anterior,revision);
  if(!inscripciones.eliminar(id,revision))conflicto();
  inscripciones.cambio(id,"ELIMINADA",actor,anterior,null);
 }
 private InscripcionAdministrativa buscar(Long id){return inscripciones.buscar(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Inscripción no encontrada."));}
 private Usuario usuario(Long id){if(id==null||id<=0)throw new IllegalArgumentException("Selecciona una cuenta válida.");var u=usuarios.buscarPorId(id).orElseThrow(()->new IllegalArgumentException("La cuenta seleccionada no existe."));if(!u.isActivo()||u.isBloqueadoAdmin())throw new IllegalArgumentException("La cuenta seleccionada está desactivada o bloqueada.");return u;}
 private void estudiante(Long id){if(!Set.of(RolUsuario.CLIENTE,RolUsuario.ESTUDIANTE).contains(usuario(id).getRol()))throw new IllegalArgumentException("Selecciona una cuenta de cliente o ejecutivo.");}
 private void programa(Long id){if(id==null||id<=0)throw new IllegalArgumentException("Selecciona un programa válido.");var p=programas.buscarPorId(id).orElseThrow(()->new IllegalArgumentException("El programa seleccionado no existe."));if(!p.isActivo())throw new IllegalArgumentException("El programa seleccionado está inactivo.");}
 private void comprobarRevision(InscripcionAdministrativa i,long r){if(i.revision()!=r)conflicto();}
 private void conflicto(){throw new ResponseStatusException(HttpStatus.CONFLICT,"La inscripción cambió. Actualiza la lista antes de guardar.");}
}
