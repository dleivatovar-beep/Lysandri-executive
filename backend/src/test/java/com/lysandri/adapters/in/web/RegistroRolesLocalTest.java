package com.lysandri.adapters.in.web;
import com.lysandri.adapters.in.web.dto.InternalRegisterRequest;
import com.lysandri.domain.ports.in.AuthUseCase;
import com.lysandri.domain.model.RolUsuario;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.security.access.AccessDeniedException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class RegistroRolesLocalTest {
 private final AuthUseCase auth=mock(AuthUseCase.class);
 private AuthController controlador(String...perfiles){var env=new MockEnvironment();env.setActiveProfiles(perfiles);var c=new AuthController(auth,env);ReflectionTestUtils.setField(c,"localRoleRegistrationEnabled",true);return c;}
 private MockHttpServletRequest local(){var r=new MockHttpServletRequest();r.setRemoteAddr("127.0.0.1");r.setServerName("127.0.0.1");r.addHeader("Origin","http://127.0.0.1:3000");return r;}
 private InternalRegisterRequest datos(String area){var r=new InternalRegisterRequest();r.setNombres("QA");r.setApellidos("Local");r.setEmail("qa@example.test");r.setPassword("Validacion123!");r.setArea(area);return r;}
 @Test void permiteElegirLosCuatroRolesLocalmente(){assertEquals(java.util.List.of("CLIENTE","ADMINISTRACION","CONTABILIDAD","GERENCIA"),controlador("original-dev","operacion").opcionesRegistro(local()).get("roles"));}
 @Test void creaPersonalLocalSinAprobacion(){var c=controlador("original-dev","operacion");for(var area:java.util.Map.of("ADMINISTRACION",RolUsuario.ADMIN,"CONTABILIDAD",RolUsuario.CONTABILIDAD,"GERENCIA",RolUsuario.GERENTE).entrySet()){when(auth.registerInternal(any(),eq(area.getValue()))).thenReturn(new AuthUseCase.AuthResponse("token",1L,"qa@example.test","QA Local",area.getValue().name(),null));var resultado=c.registerInternal(datos(area.getKey()),local());assertEquals(201,resultado.getStatusCode().value());assertEquals(area.getValue().name(),resultado.getBody().rol());}}
 @Test void origenExternoNoPuedeCrearPersonal(){var c=controlador("original-dev","operacion");var r=local();r.removeHeader("Origin");r.addHeader("Origin","https://ejemplo.com");assertThrows(AccessDeniedException.class,()->c.registerInternal(datos("ADMINISTRACION"),r));verifyNoInteractions(auth);}
 @Test void peticionReenviadaNoPuedeCrearPersonal(){var c=controlador("original-dev","operacion");var r=local();r.addHeader("X-Forwarded-For","198.51.100.4");assertThrows(AccessDeniedException.class,()->c.registerInternal(datos("ADMINISTRACION"),r));}
 @Test void produccionNoOfreceRegistroDeRoles(){var c=controlador("production");assertEquals(java.util.List.of("CLIENTE"),c.opcionesRegistro(local()).get("roles"));assertThrows(AccessDeniedException.class,()->c.registerInternal(datos("ADMINISTRACION"),local()));}
 @Test void equipoRemotoNoSeTrataComoEquipoLocal(){var c=controlador("original-dev","operacion");var r=local();r.setRemoteAddr("192.168.1.20");assertThrows(AccessDeniedException.class,()->c.registerInternal(datos("GERENCIA"),r));}
}
