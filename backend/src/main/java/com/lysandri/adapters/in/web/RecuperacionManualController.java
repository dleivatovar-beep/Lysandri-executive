package com.lysandri.adapters.in.web;
import com.lysandri.application.service.RecuperacionManualService;
import com.lysandri.adapters.out.database.entity.UsuarioEntity;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequiredArgsConstructor
public class RecuperacionManualController {
 private final RecuperacionManualService service;
 public record Nueva(@NotBlank @Size(max=150) String nombre,@NotBlank @Email @Size(max=150) String email,@NotBlank @Pattern(regexp="[+0-9 ()-]{7,30}") String telefono){}
 public record Decision(boolean autorizar,boolean identidadVerificada,@NotBlank @Size(min=15,max=1000) String nota,@NotBlank @Size(max=200) String password){}
 public record PasswordManual(boolean identidadVerificada,@NotBlank @Size(min=15,max=1000) String nota,@NotBlank @Size(max=200) String password,@NotBlank @Size(min=10,max=72) String nueva){}
 @PostMapping("/api/v1/admin/recuperaciones/{id}/password") @PreAuthorize("hasRole('ADMIN')")
 public org.springframework.http.ResponseEntity<Map<String,String>> password(@PathVariable UUID id,@Valid @RequestBody PasswordManual body,@AuthenticationPrincipal UsuarioEntity actor){
  if(actor==null)throw new org.springframework.security.access.AccessDeniedException("Inicia sesión.");
  service.establecerPassword(id,actor.getIdUser(),body.password(),body.identidadVerificada(),body.nota(),body.nueva());
  return org.springframework.http.ResponseEntity.ok().header("Cache-Control","no-store").body(Map.of("mensaje","Contraseña actualizada. Entrega la nueva contraseña a la persona verificada por un canal seguro. Sus sesiones anteriores quedaron invalidadas."));
 }
 @PostMapping("/api/v1/auth/recuperacion-manual")
 public Map<String,String> solicitar(@Valid @RequestBody Nueva body,HttpServletRequest request){var id=service.solicitar(body.nombre(),body.email(),body.telefono(),request.getRemoteAddr());return Map.of("referencia",id.toString(),"mensaje","Solicitud recibida. El encargado revisará tus datos y deberá verificar tu identidad antes de autorizar un cambio de contraseña. Conserva este código para consultar tu solicitud.");}
 @GetMapping("/api/v1/admin/recuperaciones") @PreAuthorize("hasRole('ADMIN')")
 public List<RecuperacionManualService.Solicitud> listar(){return service.listar();}
 @PostMapping("/api/v1/admin/recuperaciones/{id}/resolver") @PreAuthorize("hasRole('ADMIN')")
 public org.springframework.http.ResponseEntity<RecuperacionManualService.Permiso> resolver(@PathVariable UUID id,@Valid @RequestBody Decision body,@AuthenticationPrincipal UsuarioEntity actor){
  if(actor==null)throw new org.springframework.security.access.AccessDeniedException("Inicia sesión.");
  return org.springframework.http.ResponseEntity.ok().header("Cache-Control","no-store").body(service.resolver(id,actor.getIdUser(),body.password(),body.autorizar(),body.identidadVerificada(),body.nota()));
 }
}
