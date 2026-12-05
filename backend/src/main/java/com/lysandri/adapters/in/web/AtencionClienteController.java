package com.lysandri.adapters.in.web;
import com.lysandri.adapters.out.database.entity.UsuarioEntity;
import com.lysandri.application.service.*;
import com.lysandri.domain.model.SolicitudSoporte;
import com.lysandri.domain.model.SolicitudSoporte.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/v1/atencion") @RequiredArgsConstructor
public class AtencionClienteController {
    private final SoporteService soporte;
    private final AtencionClienteService atencion;
    public record Crear(@NotNull Categoria categoria,@NotBlank @Size(max=120) String nombre,
            @NotBlank @Email @Size(max=150) String email,@Size(max=30) String telefono,
            @NotBlank @Size(min=10,max=2000) String mensaje,@AssertTrue boolean consentimiento) {}
    public record Actualizar(@NotNull Estado estado,@NotNull @Size(max=4000) String respuesta,@PositiveOrZero long version) {}
    @PostMapping("/solicitudes")
    public ResponseEntity<SoporteService.Recepcion> crear(@AuthenticationPrincipal UsuarioEntity usuario,@Valid @RequestBody Crear body) {
        return ResponseEntity.status(201).body(soporte.crear(usuario==null?null:usuario.getIdUser(),
            new SoporteService.Nuevo(body.categoria(),body.nombre(),body.email(),body.telefono(),body.mensaje())));
    }
    @GetMapping("/mis-solicitudes") @PreAuthorize("isAuthenticated()")
    public List<SolicitudSoporte> propias(@AuthenticationPrincipal UsuarioEntity u) {return soporte.propias(id(u));}
    @GetMapping("/mis-compras") @PreAuthorize("isAuthenticated()")
    public List<AtencionClienteService.Compra> compras(@AuthenticationPrincipal UsuarioEntity u) {return atencion.compras(id(u));}
    @GetMapping("/seguimiento/{referencia}")
    public SolicitudSoporte seguimiento(@PathVariable String referencia,@RequestHeader(value="X-Support-Token",required=false) String token,
            @AuthenticationPrincipal UsuarioEntity u) {return soporte.seguimiento(referencia,token,u==null?null:u.getIdUser());}
    @GetMapping("/administracion/solicitudes") @PreAuthorize("hasRole('ADMIN')")
    public List<SolicitudSoporte> listar() {return soporte.listar();}
    @PatchMapping("/administracion/solicitudes/{referencia}") @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SolicitudSoporte> actualizar(@PathVariable String referencia,@Valid @RequestBody Actualizar body,
            @AuthenticationPrincipal UsuarioEntity u) {
        try {return ResponseEntity.ok(soporte.actualizar(referencia,body.estado(),body.respuesta(),id(u),body.version()));}
        catch(ConcurrentModificationException e){throw new org.springframework.web.server.ResponseStatusException(HttpStatus.CONFLICT,"La solicitud cambió. Actualiza la lista antes de guardar.");}
    }    private Long id(UsuarioEntity u) {
        if(u==null) throw new org.springframework.security.access.AccessDeniedException("Inicia sesión nuevamente.");
        return u.getIdUser();
    }

}
