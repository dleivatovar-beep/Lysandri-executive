package com.lysandri.adapters.in.web;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/v1/gerencia") @RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
public class GerenciaController {
 private final JdbcTemplate jdbc;
 @GetMapping("/resumen") public Map<String,Object> resumen(){
  var estados=jdbc.queryForList("SELECT estado_orden AS estado,count(*) AS cantidad FROM ordenes GROUP BY estado_orden ORDER BY estado_orden");
  var pagos=jdbc.queryForList("SELECT moneda,count(*) AS operaciones,sum(total) AS importe FROM ordenes WHERE estado_orden='PAGADO' GROUP BY moneda ORDER BY moneda");
  return Map.of("programas",jdbc.queryForObject("SELECT count(*) FROM programa WHERE activo",Long.class),"compras",jdbc.queryForObject("SELECT count(*) FROM ordenes",Long.class),"pagosConfirmados",jdbc.queryForObject("SELECT count(*) FROM ordenes WHERE estado_orden='PAGADO'",Long.class),"solicitudesPendientes",jdbc.queryForObject("SELECT count(*) FROM solicitud_soporte WHERE estado IN ('PENDIENTE','EN_ATENCION')",Long.class),"estados",estados,"pagos",pagos);
 }
}
