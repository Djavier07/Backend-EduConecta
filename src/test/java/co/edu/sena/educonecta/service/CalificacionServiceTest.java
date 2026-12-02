package co.edu.sena.educonecta.service;

import co.edu.sena.educonecta.domain.Asignatura;
import co.edu.sena.educonecta.domain.Calificacion;
import co.edu.sena.educonecta.domain.EstadoAsignatura;
import co.edu.sena.educonecta.domain.Rol;
import co.edu.sena.educonecta.domain.Usuario;
import co.edu.sena.educonecta.dto.Requests.CalificacionRequest;
import co.edu.sena.educonecta.dto.Responses.CalificacionResponse;
import co.edu.sena.educonecta.exception.BusinessException;
import co.edu.sena.educonecta.exception.NotFoundException;
import co.edu.sena.educonecta.repository.AsignaturaRepository;
import co.edu.sena.educonecta.repository.CalificacionRepository;
import co.edu.sena.educonecta.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CalificacionServiceTest {

    @Mock
    private CalificacionRepository calificaciones;
    @Mock
    private UsuarioRepository usuarios;
    @Mock
    private AsignaturaRepository asignaturas;
    @Mock
    private AccesoService acceso;

    private CalificacionService service;
    private Usuario estudiante;
    private Asignatura matematicas;

    @BeforeEach
    void setUp() {
        service = new CalificacionService(calificaciones, usuarios, asignaturas, acceso);

        estudiante = new Usuario();
        estudiante.setId(1);
        estudiante.setRol(Rol.ESTUDIANTE);

        matematicas = new Asignatura();
        matematicas.setId(10);
        matematicas.setNombre("Matematicas");
        matematicas.setEstado(EstadoAsignatura.ACTIVA);
    }

    private CalificacionRequest request(String nota) {
        return new CalificacionRequest(1, 10, new BigDecimal(nota), "Parcial", null, "ok");
    }

    @Test
    @DisplayName("Caso exitoso: registra la calificación y usa la fecha de hoy si no se envía")
    void registraCalificacion() {
        when(usuarios.findById(1)).thenReturn(Optional.of(estudiante));
        when(asignaturas.findById(10)).thenReturn(Optional.of(matematicas));
        when(calificaciones.saveAndFlush(any(Calificacion.class))).thenAnswer(inv -> {
            Calificacion c = inv.getArgument(0);
            c.setId(100);
            return c;
        });

        CalificacionResponse r = service.registrar(request("3.8"));

        ArgumentCaptor<Calificacion> captor = ArgumentCaptor.forClass(Calificacion.class);
        verify(calificaciones).saveAndFlush(captor.capture());
        assertThat(captor.getValue().getFecha()).isEqualTo(LocalDate.now());
        assertThat(r.id()).isEqualTo(100);
        assertThat(r.nota()).isEqualByComparingTo("3.8");
        assertThat(r.asignatura()).isEqualTo("Matematicas");
    }

    @Test
    @DisplayName("Estudiante inexistente -> NotFoundException y no se guarda nada")
    void estudianteInexistente() {
        when(usuarios.findById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.registrar(request("3.0"))).isInstanceOf(NotFoundException.class);
        verify(calificaciones, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Asignatura inexistente -> NotFoundException")
    void asignaturaInexistente() {
        when(usuarios.findById(1)).thenReturn(Optional.of(estudiante));
        when(asignaturas.findById(10)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.registrar(request("3.0"))).isInstanceOf(NotFoundException.class);
        verify(calificaciones, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Solo se califica a usuarios con rol ESTUDIANTE")
    void usuarioNoEsEstudiante() {
        estudiante.setRol(Rol.PROFESOR);
        when(usuarios.findById(1)).thenReturn(Optional.of(estudiante));

        assertThatThrownBy(() -> service.registrar(request("3.0")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("ESTUDIANTE");
        verify(calificaciones, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("No se califica en una asignatura INACTIVA")
    void asignaturaInactiva() {
        matematicas.setEstado(EstadoAsignatura.INACTIVA);
        when(usuarios.findById(1)).thenReturn(Optional.of(estudiante));
        when(asignaturas.findById(10)).thenReturn(Optional.of(matematicas));

        assertThatThrownBy(() -> service.registrar(request("3.0")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("no está ACTIVA");
        verify(calificaciones, never()).saveAndFlush(any());
    }
}
