package com.lysandri.domain.ports.out;
import com.lysandri.domain.model.SolicitudSoporte;
import java.util.List;
import java.util.Optional;
public interface SoporteRepositoryPort {
    SolicitudSoporte crear(SolicitudSoporte solicitud);
    Optional<SolicitudSoporte> buscar(String referencia);
    List<SolicitudSoporte> porUsuario(Long idUsuario);
    List<SolicitudSoporte> listar();
    boolean actualizar(Long id, SolicitudSoporte.Estado estado, String respuesta, Long responsable, long version);
}
