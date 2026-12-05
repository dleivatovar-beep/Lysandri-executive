package com.lysandri.adapters.in.web;
import com.lysandri.adapters.out.database.entity.UsuarioEntity;
import com.lysandri.application.service.InscripcionAdministrativaService;
import com.lysandri.domain.model.InscripcionAdministrativa;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import java.util.List;
@RestController @RequestMapping("/api/v1/inscripciones") @PreAuthorize("hasRole('ADMIN')") @Validated @RequiredArgsConstructor
public class InscripcionAdministrativaController {
 private final InscripcionAdministrativaService servicio;
 public record Registro(@NotNull @Positive Long usuarioId,@NotNull @Positive Long programaId){}
 public record Docente(@NotNull @Positive Long docenteId,@NotNull @PositiveOrZero Long revision){}
 @GetMapping public List<InscripcionAdministrativa> listar(){return servicio.listar();}
 @PostMapping public ResponseEntity<InscripcionAdministrativa> registrar(@Valid @RequestBody Registro r,@AuthenticationPrincipal UsuarioEntity u){return ResponseEntity.status(201).body(servicio.registrar(r.usuarioId(),r.programaId(),actor(u)));}
 @PutMapping("/{id}/docente") public InscripcionAdministrativa asignar(@PathVariable @Positive Long id,@Valid @RequestBody Docente d,@AuthenticationPrincipal UsuarioEntity u){return servicio.asignar(id,d.docenteId(),actor(u),d.revision());}
 @DeleteMapping("/{id}/docente") public InscripcionAdministrativa retirar(@PathVariable @Positive Long id,@RequestParam @PositiveOrZero long revision,@AuthenticationPrincipal UsuarioEntity u){return servicio.retirarDocente(id,actor(u),revision);}
 public record Edicion(@NotNull @Positive Long usuarioId,@NotNull @Positive Long programaId,@NotNull @PositiveOrZero Long revision){}
 @PutMapping("/{id}") public InscripcionAdministrativa editar(@PathVariable @Positive Long id,@Valid @RequestBody Edicion e,@AuthenticationPrincipal UsuarioEntity u){return servicio.editar(id,e.usuarioId(),e.programaId(),actor(u),e.revision());}
 @DeleteMapping("/{id}") public ResponseEntity<Void> eliminar(@PathVariable @Positive Long id,@RequestParam @PositiveOrZero long revision,@AuthenticationPrincipal UsuarioEntity u){servicio.eliminar(id,actor(u),revision);return ResponseEntity.noContent().build();}
 private Long actor(UsuarioEntity u){if(u==null)throw new org.springframework.security.access.AccessDeniedException("Inicia sesión nuevamente.");return u.getIdUser();}
}
