package com.lysandri.application.service;

import com.lysandri.domain.model.SolicitudInformacion;
import com.lysandri.domain.ports.in.SolicitudInformacionUseCase;
import com.lysandri.domain.ports.out.SolicitudInformacionRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SolicitudInformacionService implements SolicitudInformacionUseCase {

    private final SolicitudInformacionRepositoryPort repository;

    @Override
    @Transactional
    public SolicitudInformacion registrarSolicitud(CreateSolicitudCommand command) {
        log.info("Registrando solicitud de información corporativa para programa ID: {}", command.idPrograma());

        SolicitudInformacion solicitud = SolicitudInformacion.builder()
                .idPrograma(command.idPrograma())
                .nombreCompleto(command.nombreCompleto())
                .email(command.email())
                .telefono(command.telefono())
                .empresa(command.empresa())
                .cargo(command.cargo())
                .mensaje(command.mensaje())
                .estado("PENDIENTE")
                .fechaCreacion(OffsetDateTime.now())
                .build();

        return repository.guardar(solicitud);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SolicitudInformacion> listarSolicitudes() {
        return repository.listarTodas();
    }

    @Override
    @Transactional(readOnly = true)
    public SolicitudInformacion obtenerPorId(Long id) {
        return repository.buscarPorId(id)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND,"Solicitud no encontrada."));
    }

    @Override
    @Transactional
    public SolicitudInformacion actualizarEstado(Long id, String estado) {
        log.info("Actualizando estado de solicitud ID {} a {}", id, estado);
        String normalizado=estado==null?"":estado.trim().toUpperCase(java.util.Locale.ROOT);
        if(!java.util.Set.of("PENDIENTE","CONTACTADA","CERRADA").contains(normalizado))throw new IllegalArgumentException("Selecciona un estado válido: pendiente, contactada o cerrada.");
        SolicitudInformacion existente = obtenerPorId(id);
        existente.setEstado(normalizado);
        return repository.guardar(existente);
    }

    @Override
    @Transactional
    public void eliminarSolicitud(Long id) {
        log.info("Eliminando solicitud ID {}", id);
        obtenerPorId(id);
        repository.eliminar(id);
    }
}
