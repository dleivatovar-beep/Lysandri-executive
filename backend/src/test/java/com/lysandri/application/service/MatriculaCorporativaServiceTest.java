package com.lysandri.application.service;

import com.lysandri.domain.model.Programa;
import com.lysandri.domain.model.RolUsuario;
import com.lysandri.domain.model.Usuario;
import com.lysandri.domain.ports.in.MatriculaCorporativaUseCase;
import com.lysandri.domain.ports.in.SolicitudInformacionUseCase;
import com.lysandri.domain.ports.out.LmsClientPort;
import com.lysandri.domain.ports.out.NotificationPort;
import com.lysandri.domain.ports.out.ProgramRepositoryPort;
import com.lysandri.domain.ports.out.UserRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MatriculaCorporativaServiceTest {

    @Mock
    private ProgramRepositoryPort programRepository;

    @Mock
    private UserRepositoryPort userRepository;

    @Mock
    private LmsClientPort lmsClientPort;

    @Mock
    private NotificationPort notificationPort;

    @Mock
    private SolicitudInformacionUseCase solicitudInformacionUseCase;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private com.lysandri.adapters.out.database.repository.SpringDataLoteMatriculaRepository loteMatriculaRepository;

    @InjectMocks
    private MatriculaCorporativaService matriculaCorporativaService;

    private Programa programaMock;

    @BeforeEach
    void setUp() {
        programaMock = Programa.builder()
                .idPrograma(10L)
                .titulo("IA para Directores")
                .precio(new BigDecimal("1200.00"))
                .moodleCourseId(202L)
                .activo(true)
                .moodleVerificado(true)
                .build();
    }

    @Test
    void matricularNomina_exitosoParaMultiplesColaboradores() {
        when(programRepository.buscarPorId(10L)).thenReturn(Optional.of(programaMock));
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$encodedPassword");

        // Colaborador 1: nuevo en DB y nuevo en Moodle
        when(userRepository.buscarPorEmail("c1@banco.com")).thenReturn(Optional.empty());
        when(userRepository.guardar(any(Usuario.class))).thenAnswer(i -> {
            Usuario u = i.getArgument(0);
            u.setIdUser(100L);
            return u;
        });
        when(lmsClientPort.buscarUsuarioPorEmail("c1@banco.com")).thenReturn(Optional.empty());
        when(lmsClientPort.crearUsuario(eq("c1"), anyString(), eq("Carlos"), eq("Mendoza"), eq("c1@banco.com")))
                .thenReturn(701L);

        // Colaborador 2: ya existente en DB con moodleUserId
        Usuario usuarioExistente = Usuario.builder()
                .idUser(101L)
                .nombres("Ana")
                .apellidos("García")
                .email("ana@banco.com")
                .activo(true)
                .moodleUserId(702L)
                .rol(RolUsuario.CLIENTE)
                .build();
        when(userRepository.buscarPorEmail("ana@banco.com")).thenReturn(Optional.of(usuarioExistente));

        MatriculaCorporativaUseCase.MatricularNominaCommand command = new MatriculaCorporativaUseCase.MatricularNominaCommand(
                10L,
                55L,
                "Banco Continental",
                List.of(
                        new MatriculaCorporativaUseCase.ColaboradorItem("Carlos", "Mendoza", "c1@banco.com", "Jefe TI", "999111222"),
                        new MatriculaCorporativaUseCase.ColaboradorItem("Ana", "García", "ana@banco.com", "Analista", "999333444")
                ),
                true,
                "Lote inicial de 2 participantes"
        );

        MatriculaCorporativaUseCase.MatriculaNominaResponse respuesta = matriculaCorporativaService.matricularNomina(command);

        assertNotNull(respuesta);
        assertEquals(2, respuesta.totalProcesados());
        assertEquals(2, respuesta.totalExitosos());
        assertEquals(0, respuesta.totalFallidos());
        assertEquals("Banco Continental", respuesta.empresaNombre());
        assertEquals("IA para Directores", respuesta.programaTitulo());

        // Verificar matrículas en Moodle
        verify(lmsClientPort).matricularUsuarioEnCurso(eq(701L), eq(202L), eq(5));
        verify(lmsClientPort).matricularUsuarioEnCurso(eq(702L), eq(202L), eq(5));

        // Verificar actualización de solicitud In-Company
        verify(solicitudInformacionUseCase).actualizarEstado(eq(55L), eq("CERRADA"));

        // Verificar persistencia de auditoría del lote
        verify(loteMatriculaRepository).save(any());
    }

    @Test
    void matricularNomina_errorSiProgramaNoExiste() {
        when(programRepository.buscarPorId(999L)).thenReturn(Optional.empty());

        MatriculaCorporativaUseCase.MatricularNominaCommand command = new MatriculaCorporativaUseCase.MatricularNominaCommand(
                999L,
                "Empresa X",
                List.of(new MatriculaCorporativaUseCase.ColaboradorItem("Juan", "Pérez", "juan@x.com", null, null))
        );

        assertThrows(IllegalArgumentException.class, () -> matriculaCorporativaService.matricularNomina(command));
    }

    @Test void programaSinVerificarNoCreaCuentasNiLlamaAlAula(){
        programaMock.setMoodleVerificado(false);when(programRepository.buscarPorId(10L)).thenReturn(Optional.of(programaMock));
        assertThrows(IllegalStateException.class,()->matriculaCorporativaService.matricularNomina(command(List.of(item("uno@empresa.com")))));
        verifyNoInteractions(userRepository,lmsClientPort,notificationPort,loteMatriculaRepository);
    }
    @Test void programaInactivoNoMatricula(){
        programaMock.setActivo(false);when(programRepository.buscarPorId(10L)).thenReturn(Optional.of(programaMock));
        assertThrows(IllegalArgumentException.class,()->matriculaCorporativaService.matricularNomina(command(List.of(item("uno@empresa.com")))));verifyNoInteractions(lmsClientPort,userRepository);
    }
    @Test void duplicadosNormalizadosSeRechazanAntesDeCrearUsuarios(){
        when(programRepository.buscarPorId(10L)).thenReturn(Optional.of(programaMock));
        assertThrows(IllegalArgumentException.class,()->matriculaCorporativaService.matricularNomina(command(List.of(item("Uno@empresa.com"),item(" uno@empresa.com ")))));verifyNoInteractions(lmsClientPort,userRepository,loteMatriculaRepository);
    }
    @Test void falloDeMatriculaNoCierraSolicitud(){
        when(programRepository.buscarPorId(10L)).thenReturn(Optional.of(programaMock));
        when(userRepository.buscarPorEmail("uno@empresa.com")).thenReturn(Optional.of(Usuario.builder().activo(true).moodleUserId(1L).build()));
        doThrow(new IllegalStateException("Aula no disponible")).when(lmsClientPort).matricularUsuarioEnCurso(1L,202L,5);
        var result=matriculaCorporativaService.matricularNomina(command(List.of(item("uno@empresa.com"))));assertEquals(1,result.totalFallidos());verify(solicitudInformacionUseCase,never()).actualizarEstado(any(),any());verify(loteMatriculaRepository).save(any());
    }
    @Test void usuarioExistenteNoRecibeUnaClaveInventada(){
        when(programRepository.buscarPorId(10L)).thenReturn(Optional.of(programaMock));
        when(userRepository.buscarPorEmail("uno@empresa.com")).thenReturn(Optional.of(Usuario.builder().activo(true).moodleUserId(1L).build()));
        var result=matriculaCorporativaService.matricularNomina(command(List.of(item("uno@empresa.com"))));assertNull(result.resultados().get(0).passwordGenerada());verifyNoInteractions(notificationPort);
    }
    @Test void errorDePersistenciaDelLoteNoDevuelveExito(){
        when(programRepository.buscarPorId(10L)).thenReturn(Optional.of(programaMock));
        when(userRepository.buscarPorEmail("uno@empresa.com")).thenReturn(Optional.of(Usuario.builder().activo(true).moodleUserId(1L).build()));
        when(loteMatriculaRepository.save(any())).thenThrow(new IllegalStateException("Base no disponible"));
        assertThrows(IllegalStateException.class,()->matriculaCorporativaService.matricularNomina(command(List.of(item("uno@empresa.com")))));
    }
    private MatriculaCorporativaUseCase.ColaboradorItem item(String email){return new MatriculaCorporativaUseCase.ColaboradorItem("Juan","Pérez",email,null,null);}
    private MatriculaCorporativaUseCase.MatricularNominaCommand command(List<MatriculaCorporativaUseCase.ColaboradorItem> items){return new MatriculaCorporativaUseCase.MatricularNominaCommand(10L,55L,"Empresa",items,true,null);}
}
