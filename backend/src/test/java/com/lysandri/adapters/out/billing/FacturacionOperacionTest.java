package com.lysandri.adapters.out.billing;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import com.lysandri.adapters.out.database.repository.SpringDataComprobantePagoRepository;
import com.lysandri.domain.ports.out.CorrelativoComprobantePort;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class FacturacionOperacionTest {
 @Test void noEmiteNiAnulaComprobantesComoSiExistieraProveedorReal(){var repo=mock(SpringDataComprobantePagoRepository.class);var correlativos=mock(CorrelativoComprobantePort.class);var adapter=new BillingServiceAdapter(repo,correlativos);ReflectionTestUtils.setField(adapter,"modoOperacion","OPERACION");assertThrows(ResponseStatusException.class,()->adapter.emitirComprobante(null));assertThrows(ResponseStatusException.class,()->adapter.anularComprobante(1L,"Motivo"));verifyNoInteractions(repo,correlativos);}
}
