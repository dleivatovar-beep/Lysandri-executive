package com.lysandri.adapters.in.web;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@SpringJUnitConfig(GerenciaSecurityTest.Config.class)
class GerenciaSecurityTest {
 @Configuration @EnableMethodSecurity static class Config {
  @Bean JdbcTemplate jdbc(){var j=mock(JdbcTemplate.class);when(j.queryForObject(anyString(),eq(Long.class))).thenReturn(0L);return j;}
  @Bean GerenciaController controlador(JdbcTemplate j){return new GerenciaController(j);}
 }
 @Autowired GerenciaController c;
 @Test @WithMockUser(roles="GERENTE") void gerenteConsultaDatosRealesSinDatosPersonales(){var r=c.resumen();assertEquals(0L,r.get("compras"));assertFalse(r.containsKey("usuarios"));}
 @Test @WithMockUser(roles="CLIENTE") void clienteNoConsultaResumenDeGerencia(){assertThrows(AccessDeniedException.class,()->c.resumen());}
 @Test @WithMockUser(roles="ADMIN") void administradorConsultaResumen(){assertDoesNotThrow(()->c.resumen());}
}
