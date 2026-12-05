package com.lysandri.exception;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class OperacionHttpStatusTest {
 @Test void medioNoHabilitadoDevuelve503(){var r=new GlobalExceptionHandler().handleResponseStatus(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Medio no habilitado"));assertEquals(503,r.getStatusCode().value());}
 @Test void rutasDeModulosRetiradosDevuelven404(){var r=new GlobalExceptionHandler().handleMissingRoute(mock(NoResourceFoundException.class));assertEquals(404,r.getStatusCode().value());}
}
