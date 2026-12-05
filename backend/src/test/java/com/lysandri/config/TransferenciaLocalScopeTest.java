package com.lysandri.config;
import com.lysandri.application.service.TransferenciaLocalService;
import com.lysandri.adapters.in.web.TransferenciaLocalController;
import com.lysandri.domain.ports.out.ProgramRepositoryPort;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.Map;
import static org.mockito.Mockito.mock;
import static org.junit.jupiter.api.Assertions.*;
class TransferenciaLocalScopeTest {
 private boolean disponible(boolean habilitado,String... perfiles){try(var c=new AnnotationConfigApplicationContext()){
  c.getEnvironment().setActiveProfiles(perfiles);c.getEnvironment().getPropertySources().addFirst(new MapPropertySource("local",Map.of("app.transferencia-local.enabled",habilitado,"jwt.expiration",3600000)));
  c.registerBean(JdbcTemplate.class,()->mock(JdbcTemplate.class));c.registerBean(ProgramRepositoryPort.class,()->mock(ProgramRepositoryPort.class));c.registerBean(CuentasBancariasProperties.class,CuentasBancariasProperties::new);
  c.registerBean(com.lysandri.security.JwtService.class,()->mock(com.lysandri.security.JwtService.class));
  c.register(TransferenciaLocalService.class,TransferenciaLocalController.class);c.refresh();return c.getBeansOfType(TransferenciaLocalController.class).size()==1;
 }}
 @Test void soloExisteEnOriginalDevConHabilitacionExplicita(){assertTrue(disponible(true,"original-dev","operacion"));assertFalse(disponible(false,"original-dev","operacion"));}
 @Test void noExisteEnProduccionAunqueSeHabiliteLaPropiedad(){assertFalse(disponible(true,"production"));assertFalse(disponible(true,"prod","original-dev"));assertFalse(disponible(true,"production","original-dev"));}
 @Test void noExisteEnClonNiEnTest(){assertFalse(disponible(true,"clone"));assertFalse(disponible(true,"test","original-dev"));}
}
