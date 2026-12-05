package com.lysandri.adapters.in.web;
import com.lysandri.application.service.TransferenciaLocalService;
import com.lysandri.adapters.in.web.dto.CreateOrderRequest;
import com.lysandri.adapters.out.database.entity.UsuarioEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.context.annotation.Profile;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import jakarta.validation.Valid;
import java.util.*;
@RestController @RequiredArgsConstructor @RequestMapping("/api/v1/local/transferencias")
@Profile("original-dev & !production & !prod & !clone & !test")
@ConditionalOnProperty(name="app.transferencia-local.enabled",havingValue="true")
public class TransferenciaLocalController {
 private final TransferenciaLocalService servicio;
 @PostMapping @PreAuthorize("permitAll()") public Map<String,Object> registrar(@AuthenticationPrincipal UsuarioEntity usuario,@Valid @RequestBody CreateOrderRequest request){return servicio.registrar(usuario,request);}
 @GetMapping @PreAuthorize("hasRole('ADMIN')") public List<Map<String,Object>> listar(){return servicio.listar();}
}
