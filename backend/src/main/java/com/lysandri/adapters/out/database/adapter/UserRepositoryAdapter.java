package com.lysandri.adapters.out.database.adapter;

import com.lysandri.adapters.out.database.entity.UsuarioEntity;
import com.lysandri.adapters.out.database.repository.SpringDataUserRepository;
import com.lysandri.domain.model.RolUsuario;
import com.lysandri.domain.model.Usuario;
import com.lysandri.domain.ports.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepositoryPort {
    @org.springframework.beans.factory.annotation.Value("${app.runtime.mode:DESARROLLO}")
    private String modoOperacion;
    private boolean visibleEnOperacion(UsuarioEntity u){
        if(!"OPERACION".equals(modoOperacion))return true;
        return u.getEmail()==null || !u.getEmail().toLowerCase(java.util.Locale.ROOT).matches(".*(@example\\.(test|com|org)|\\.(invalid|test))$");
    }


    private final SpringDataUserRepository repository;

    @Override
    public Usuario guardar(Usuario usuario) {
        UsuarioEntity entity = toEntity(usuario);
        UsuarioEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Usuario> buscarPorId(Long idUser) {
        return repository.findById(idUser).map(this::toDomain);
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return repository.findByEmail(email).map(this::toDomain);
    }

    @Override
    public boolean existePorEmail(String email) {
        return repository.existsByEmail(email);
    }

    @Override
    public boolean activarRegistroPropio(Long idUser) {
        return repository.activarRegistroPropio(idUser) == 1;
    }

    @Override
    public List<Usuario> listarTodos() {
        return repository.findAll().stream().filter(this::visibleEnOperacion)
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Usuario> listarPorRol(RolUsuario rol) {
        return repository.findByRol(rol).stream().filter(this::visibleEnOperacion)
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Usuario> buscarPorTexto(String query) {
        return repository.buscarPorTexto(query).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void eliminar(Long idUser) {
        repository.deleteById(idUser);
    }

    private UsuarioEntity toEntity(Usuario d) {
        return UsuarioEntity.builder()
                .idUser(d.getIdUser())
                .moodleUserId(d.getMoodleUserId())
                .nombres(d.getNombres())
                .apellidos(d.getApellidos())
                .email(d.getEmail())
                .passw(d.getPassw())
                .telefono(d.getTelefono())
                .rol(d.getRol() != null ? d.getRol() : RolUsuario.CLIENTE)
                .activo(d.isActivo())
                .bloqueadoAdmin(d.isBloqueadoAdmin())
                .pendienteActivacion(d.isPendienteActivacion())
                .fechaCreacion(d.getFechaCreacion() != null ? d.getFechaCreacion() : java.time.OffsetDateTime.now())
                .fechaActualizacion(d.getFechaActualizacion() != null ? d.getFechaActualizacion() : java.time.OffsetDateTime.now())
                .build();
    }

    public Usuario toDomain(UsuarioEntity e) {
        return Usuario.builder()
                .idUser(e.getIdUser())
                .moodleUserId(e.getMoodleUserId())
                .nombres(e.getNombres())
                .apellidos(e.getApellidos())
                .email(e.getEmail())
                .passw(e.getPassw())
                .telefono(e.getTelefono())
                .rol(e.getRol())
                .activo(e.isActivo())
                .bloqueadoAdmin(e.isBloqueadoAdmin())
                .pendienteActivacion(e.isPendienteActivacion())
                .fechaCreacion(e.getFechaCreacion())
                .fechaActualizacion(e.getFechaActualizacion())
                .build();
    }
}
