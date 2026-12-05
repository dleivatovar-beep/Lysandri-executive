package com.lysandri.adapters.in.web;
import com.lysandri.application.service.*;
import com.lysandri.adapters.out.database.entity.UsuarioEntity;
import com.lysandri.domain.model.SolicitudSoporte.Estado;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
@SpringJUnitConfig(AtencionClienteControllerSecurityTest.Config.class)
class AtencionClienteControllerSecurityTest {
 @Configuration @EnableMethodSecurity static class Config {
  @Bean SoporteService soporte(){return mock(SoporteService.class);}
  @Bean AtencionClienteService atencion(){return mock(AtencionClienteService.class);}
  @Bean AtencionClienteController controlador(SoporteService s,AtencionClienteService a){return new AtencionClienteController(s,a);}
 }
 @Autowired AtencionClienteController controlador;
 @Test void anonimoNoConsultaPrivados(){
  assertThrows(AuthenticationCredentialsNotFoundException.class,()->controlador.listar());
  assertThrows(AuthenticationCredentialsNotFoundException.class,()->controlador.compras(null));
  assertThrows(AuthenticationCredentialsNotFoundException.class,()->controlador.propias(null));
 }
 @Test @WithMockUser(roles="ESTUDIANTE") void clienteNoAdministraSolicitudes(){
  assertThrows(AccessDeniedException.class,()->controlador.listar());
  assertThrows(AccessDeniedException.class,()->controlador.actualizar("ATC-123456789012",new AtencionClienteController.Actualizar(Estado.RESUELTA,"Respuesta",0),null));
 }
 @Test @WithMockUser(roles="CONTABILIDAD") void otrosRolesNoAdministranLaBandeja(){assertThrows(AccessDeniedException.class,()->controlador.listar());}
 @Test @WithMockUser(roles="ADMIN") void adminConsultaLaBandeja(){assertDoesNotThrow(()->controlador.listar());}
 @Test @WithMockUser(roles="ESTUDIANTE") void principalAusenteNoPermiteConsultarCompras(){assertThrows(AccessDeniedException.class,()->controlador.compras(null));}
}
