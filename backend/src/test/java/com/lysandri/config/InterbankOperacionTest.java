package com.lysandri.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.ClassPathResource;
import static org.junit.jupiter.api.Assertions.*;

class InterbankOperacionTest {
    private CuentasBancariasProperties cuentas() throws Exception {
        var env = new StandardEnvironment();
        for (var fuente : new YamlPropertySourceLoader().load("operacion", new ClassPathResource("application-operacion.yml")))
            env.getPropertySources().addFirst(fuente);
        return Binder.get(env).bind("app.bancos", Bindable.of(CuentasBancariasProperties.class)).orElseThrow(IllegalStateException::new);
    }
    @Test void interbankDisponibleEnDolaresConTitularYDestinoConfirmados() throws Exception {
        var cuenta = cuentas().obtenerCuentas().stream().filter(c -> "interbank-oficial".equals(c.getId())).findFirst().orElseThrow();
        assertTrue(cuenta.isActivo());
        assertEquals("USD", cuenta.getMoneda());
        assertEquals("LISANDRO ROLANDO GOMEZ BALDEON", cuenta.getTitular().toUpperCase(java.util.Locale.ROOT));
        assertEquals("488-3421127895", cuenta.getNumeroCuenta());
        assertEquals("003-488-013421127895-44", cuenta.getCci());
    }
    @Test void admiteDolaresYRechazaSolesParaLaMismaCuenta() throws Exception {
        var c = cuentas();
        assertDoesNotThrow(() -> c.resolverDestinoCanonico("TRANSFERENCIA", "INTERBANK", "488-3421127895", "USD", true));
        assertThrows(IllegalArgumentException.class, () -> c.resolverDestinoCanonico("TRANSFERENCIA", "INTERBANK", "488-3421127895", "PEN", true));
    }
    @Test void bcpPermaneceDeshabilitadoHastaConfirmarSusDatos() throws Exception {
        var c = cuentas();
        assertFalse(c.obtenerCuentas().stream().filter(x -> "bcp-oficial".equals(x.getId())).findFirst().orElseThrow().isActivo());
        assertThrows(IllegalArgumentException.class, () -> c.resolverDestinoCanonico("TRANSFERENCIA", "BCP", "355-38314750-0-04", "PEN", true));
    }
}
