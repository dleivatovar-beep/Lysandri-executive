package com.lysandri.application.service;
import com.lysandri.domain.model.SolicitudSoporte;
import com.lysandri.domain.model.SolicitudSoporte.*;
import com.lysandri.domain.ports.out.SoporteRepositoryPort;
import com.lysandri.domain.ports.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.OffsetDateTime;
import java.util.*;

@Service @RequiredArgsConstructor
public class SoporteService {
    private final SoporteRepositoryPort repo;
    private final UserRepositoryPort usuarios;
    public record Nuevo(Categoria categoria,String nombre,String email,String telefono,String mensaje) {}
    public record Recepcion(String referencia,Estado estado,String tokenSeguimiento) {}
    @Transactional
    public Recepcion crear(Long usuarioId,Nuevo nuevo) {
        if(nuevo.categoria()==null || nuevo.mensaje()==null || nuevo.mensaje().strip().length()<10 || nuevo.mensaje().length()>2000)
            throw new IllegalArgumentException("Elige el motivo y describe tu consulta con entre 10 y 2000 caracteres.");
        String nombre=nuevo.nombre(),email=nuevo.email();
        if(usuarioId!=null) {
            var u=usuarios.buscarPorId(usuarioId).orElseThrow(()->new AccessDeniedException("Inicia sesión nuevamente."));
            if(!u.isActivo() || u.isBloqueadoAdmin()) throw new AccessDeniedException("La cuenta no está habilitada.");
            nombre=u.getNombreCompleto().strip();email=u.getEmail();
        }
        if(nombre==null || nombre.isBlank() || nombre.length()>120 || email==null || email.length()>150
                || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) throw new IllegalArgumentException("Indica tu nombre y un correo válido.");
        if(nuevo.telefono()!=null && nuevo.telefono().length()>30) throw new IllegalArgumentException("El teléfono es demasiado largo.");
        String ref="ATC-"+UUID.randomUUID().toString().replace("-", "").substring(0,12).toUpperCase(Locale.ROOT);
        String token=UUID.randomUUID().toString()+UUID.randomUUID();
        String area=switch(nuevo.categoria()) {
            case INSCRIPCION -> "Admisiones";
            case PAGO -> "Contabilidad";
            case ACCESO,AULA_VIRTUAL,CERTIFICADO -> "Atención académica";
            case RECLAMO,GENERAL -> "Administración";
        };
        repo.crear(new SolicitudSoporte(null,ref,usuarioId,nuevo.categoria(),area,Estado.PENDIENTE,nombre.strip(),email.strip().toLowerCase(Locale.ROOT),
            nuevo.telefono(),nuevo.mensaje().strip(),"",hash(token),OffsetDateTime.now(),OffsetDateTime.now(),0));
        return new Recepcion(ref,Estado.PENDIENTE,usuarioId==null?token:null);
    }
    @Transactional(readOnly=true)
    public List<SolicitudSoporte> propias(Long usuarioId) {
        if(usuarioId==null) throw new AccessDeniedException("Inicia sesión para revisar tus solicitudes.");
        return repo.porUsuario(usuarioId).stream().filter(s->usuarioId.equals(s.idUsuario())).toList();
    }
    @Transactional(readOnly=true)
    public SolicitudSoporte seguimiento(String referencia,String token,Long usuarioId) {
        var s=repo.buscar(referencia.strip().toUpperCase(Locale.ROOT)).orElseThrow(()->new AccessDeniedException("No se puede consultar esta solicitud."));
        boolean propia=usuarioId!=null && usuarioId.equals(s.idUsuario());
        boolean invitado=s.idUsuario()==null && token!=null && token.length()<=200
                && MessageDigest.isEqual(hash(token).getBytes(StandardCharsets.US_ASCII),s.seguimientoHash().getBytes(StandardCharsets.US_ASCII));
        if(!propia && !invitado) throw new AccessDeniedException("No se puede consultar esta solicitud.");
        return s;
    }
    @Transactional(readOnly=true) public List<SolicitudSoporte> listar() { return repo.listar(); }
    @Transactional
    public SolicitudSoporte actualizar(String referencia,Estado estado,String respuesta,Long responsable,long version) {
        var actual=repo.buscar(referencia).orElseThrow(()->new IllegalArgumentException("Solicitud no encontrada."));
        if(estado==null || respuesta==null || respuesta.length()>4000) throw new IllegalArgumentException("Indica el estado y una respuesta de hasta 4000 caracteres.");
        if((estado==Estado.RESUELTA || estado==Estado.CERRADA) && respuesta.isBlank()) throw new IllegalArgumentException("Escribe la respuesta para el cliente antes de resolver o cerrar.");
        if(!repo.actualizar(actual.id(),estado,respuesta.strip(),responsable,version)) throw new ConcurrentModificationException("La solicitud cambió. Actualiza la lista antes de guardar.");
        return repo.buscar(referencia).orElseThrow();
    }
    private static String hash(String token) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8))); }
        catch(java.security.NoSuchAlgorithmException e) {throw new IllegalStateException(e);}
    }
}
