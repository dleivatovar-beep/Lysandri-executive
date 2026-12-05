package com.lysandri.domain.ports.out;
import com.lysandri.domain.model.InscripcionAdministrativa;
import java.util.*;
public interface InscripcionRepositoryPort {
 List<InscripcionAdministrativa> listar();
 Optional<InscripcionAdministrativa> buscar(Long id);
 Optional<InscripcionAdministrativa> crear(Long usuario,Long programa);
 boolean asignar(Long id,Long docente,Long actor,long revision);
 boolean editar(Long id,Long usuario,Long programa,long revision);
 boolean eliminar(Long id,long revision);
 void cambio(Long id,String accion,Long actor,InscripcionAdministrativa anterior,InscripcionAdministrativa posterior);
 void evento(Long id,String accion,Long actor,Long anterior,Long nuevo);
}
