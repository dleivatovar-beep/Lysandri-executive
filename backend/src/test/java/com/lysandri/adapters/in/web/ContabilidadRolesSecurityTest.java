package com.lysandri.adapters.in.web;
import com.lysandri.domain.ports.out.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@org.springframework.test.context.TestPropertySource(properties="accounting.audit-pin=pin-prueba-roles")
@SpringJUnitConfig(ContabilidadRolesSecurityTest.Config.class)
class ContabilidadRolesSecurityTest {
 @Configuration @EnableMethodSecurity static class Config {
  @Bean BillingPort billing(){return mock(BillingPort.class);}
  @Bean OrderRepositoryPort orders(){return mock(OrderRepositoryPort.class);}
  @Bean AccountingAuditPort audit(){return mock(AccountingAuditPort.class);}
  @Bean Environment environment(){return mock(Environment.class);}
  @Bean InternalAccountingController controller(BillingPort b,OrderRepositoryPort o,AccountingAuditPort a,Environment e){var c=new InternalAccountingController(b,o,a,e);ReflectionTestUtils.setField(c,"auditPin","pin-prueba-roles");return c;}
 }
 @Autowired InternalAccountingController c;
 @Test @WithMockUser(roles="ADMIN") void adminNoConsultaNiExportaNiAnula(){assertThrows(AccessDeniedException.class,()->c.obtenerReporteVentas("pin-prueba-roles",null));assertThrows(AccessDeniedException.class,()->c.exportarTxtSire("pin-prueba-roles",null));assertThrows(AccessDeniedException.class,()->c.anularComprobante("pin-prueba-roles",1L,Map.of(),null));}
 @Test @WithMockUser(roles="CLIENTE") void clienteNoConsultaContabilidad(){assertThrows(AccessDeniedException.class,()->c.obtenerReporteVentas("pin-prueba-roles",null));}
 @Test @WithMockUser(roles="GERENTE") void gerenteNoConsultaContabilidad(){assertThrows(AccessDeniedException.class,()->c.obtenerReporteVentas("pin-prueba-roles",null));}
 @Test @WithMockUser(roles="AUDITOR") void otroRolInternoNoConsultaContabilidad(){assertThrows(AccessDeniedException.class,()->c.obtenerReporteVentas("pin-prueba-roles",null));}
 @Test @WithMockUser(roles="CONTABILIDAD") void contabilidadConsultaSuArea(){assertEquals(200,c.obtenerReporteVentas("pin-prueba-roles",null).getStatusCode().value());}
}
