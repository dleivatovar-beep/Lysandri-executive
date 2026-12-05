package com.lysandri.adapters.out.notification;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;
import com.lysandri.adapters.out.database.repository.SpringDataNotificacionLogRepository;
import org.springframework.test.util.ReflectionTestUtils;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class CorreoOperacionTest {
 @Test void correoNoConfiguradoNoContactaSmtpNiRegistraEnviosExitosos(){
  var sender=mock(JavaMailSender.class);var logs=mock(SpringDataNotificacionLogRepository.class);
  var adapter=new EmailNotificationAdapter(sender,logs);ReflectionTestUtils.setField(adapter,"envioHabilitado",false);
  assertThrows(IllegalStateException.class,()->adapter.enviarRecuperacion("qa@example.test","QA","enlace"));
  assertThrows(IllegalStateException.class,()->adapter.enviarEnlaceActivacion("qa@example.test","QA","enlace"));
  assertThrows(IllegalStateException.class,()->adapter.enviarAvisoCuenta("qa@example.test","CAMBIO"));
  assertThrows(IllegalStateException.class,()->adapter.enviarAccesosYFactura("qa@example.test","QA","Curso","clave",null));
  verifyNoInteractions(sender,logs);
 }
}
