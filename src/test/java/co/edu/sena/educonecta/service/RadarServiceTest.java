package co.edu.sena.educonecta.service;

import co.edu.sena.educonecta.domain.Asignatura;
import co.edu.sena.educonecta.domain.Calificacion;
import co.edu.sena.educonecta.domain.NivelAlerta;
import co.edu.sena.educonecta.domain.Rol;
import co.edu.sena.educonecta.domain.Usuario;
import co.edu.sena.educonecta.dto.Responses.RadarResponse;
import co.edu.sena.educonecta.exception.NotFoundException;
import co.edu.sena.educonecta.repository.CalificacionRepository;
import co.edu.sena.educonecta.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RadarServiceTest {

    private static final int ID_JUAN = 1;

    @Mock
    private UsuarioRepository usuarios;
    @Mock
    private CalificacionRepository calificaciones;
    @Mock
    private AccesoService acceso;

    private RadarService radar;
    private Usuario juan;

    @BeforeEach
    void setUp() {
        radar = new RadarService(usuarios, calificaciones, acceso);
        juan = new Usuario();
        juan.setId(ID_JUAN);
        juan.setNombre("Juan");
        juan.setApellido("Perez");
        juan.setRol(Rol.ESTUDIANTE);
    }

    private Calificacion nota(String materia, String valor) {
        Asignatura a = new Asignatura();
        a.setNombre(materia);
        Calificacion c = new Calificacion();
        c.setUsuario(juan);
        c.setAsignatura(a);
        c.setNota(new BigDecimal(valor));
        return c;
    }

    @Test
    @DisplayName("Caso exitoso: datos del informe -> promedio 3.25, VERDE, y Matemáticas y Ciencias requieren atención")
    void radarConLosDatosDelInforme() {
        when(usuarios.findById(ID_JUAN)).thenReturn(Optional.of(juan));
        when(calificaciones.findByUsuario_IdOrderByFechaDescIdDesc(ID_JUAN)).thenReturn(List.of(
                nota("Matematicas", "2.5"), nota("Espanol", "4.0"),
                nota("Ingles", "3.8"), nota("Ciencias", "2.7")));

        RadarResponse r = radar.consultar(ID_JUAN);

        assertThat(r.estudiante()).isEqualTo("Juan Perez");
        assertThat(r.promedio()).isEqualByComparingTo("3.25");
        assertThat(r.nivel()).isEqualTo(NivelAlerta.VERDE);
        assertThat(r.totalCalificaciones()).isEqualTo(4);
        assertThat(r.materiasQueRequierenAtencion()).extracting("asignatura")
                .containsExactly("Matematicas", "Ciencias");   // ordenadas de menor a mayor promedio
        assertThat(r.mensaje()).isNull();
    }

    @Test
    @DisplayName("Promedio 2.8 -> AMARILLO (riesgo académico)")
    void radarAmarillo() {
        when(usuarios.findById(ID_JUAN)).thenReturn(Optional.of(juan));
        when(calificaciones.findByUsuario_IdOrderByFechaDescIdDesc(ID_JUAN)).thenReturn(List.of(
                nota("Matematicas", "2.0"), nota("Espanol", "3.6")));

        RadarResponse r = radar.consultar(ID_JUAN);

        assertThat(r.promedio()).isEqualByComparingTo("2.80");
        assertThat(r.nivel()).isEqualTo(NivelAlerta.AMARILLO);
        assertThat(r.materiasQueRequierenAtencion()).extracting("asignatura").containsExactly("Matematicas");
    }

    @Test
    @DisplayName("Promedio < 2.5 -> ROJO")
    void radarRojo() {
        when(usuarios.findById(ID_JUAN)).thenReturn(Optional.of(juan));
        when(calificaciones.findByUsuario_IdOrderByFechaDescIdDesc(ID_JUAN)).thenReturn(List.of(
                nota("Matematicas", "1.0"), nota("Espanol", "3.0")));

        assertThat(radar.consultar(ID_JUAN).nivel()).isEqualTo(NivelAlerta.ROJO);
    }

    @Test
    @DisplayName("Varias notas de la misma materia se promedian antes de decidir si requiere atención")
    void agrupaNotasPorMateria() {
        when(usuarios.findById(ID_JUAN)).thenReturn(Optional.of(juan));
        when(calificaciones.findByUsuario_IdOrderByFechaDescIdDesc(ID_JUAN)).thenReturn(List.of(
                nota("Matematicas", "2.0"), nota("Matematicas", "4.5"),   // promedio 3.25 -> no requiere atención
                nota("Ciencias", "2.0")));

        RadarResponse r = radar.consultar(ID_JUAN);

        assertThat(r.materiasQueRequierenAtencion()).extracting("asignatura").containsExactly("Ciencias");
    }

    @Test
    @DisplayName("Caso límite: estudiante sin calificaciones -> promedio y nivel nulos con mensaje explicativo")
    void radarSinCalificaciones() {
        when(usuarios.findById(ID_JUAN)).thenReturn(Optional.of(juan));
        when(calificaciones.findByUsuario_IdOrderByFechaDescIdDesc(ID_JUAN)).thenReturn(List.of());

        RadarResponse r = radar.consultar(ID_JUAN);

        assertThat(r.promedio()).isNull();
        assertThat(r.nivel()).isNull();
        assertThat(r.totalCalificaciones()).isZero();
        assertThat(r.materiasQueRequierenAtencion()).isEmpty();
        assertThat(r.mensaje()).contains("aún no tiene calificaciones");
    }

    @Test
    @DisplayName("Sin permiso sobre el estudiante no se consulta ninguna calificación")
    void accesoDenegado() {
        doThrow(new AccessDeniedException("sin acceso")).when(acceso).verificarAccesoAEstudiante(ID_JUAN);

        assertThatThrownBy(() -> radar.consultar(ID_JUAN)).isInstanceOf(AccessDeniedException.class);
        verifyNoInteractions(calificaciones);
    }

    @Test
    @DisplayName("Estudiante inexistente -> NotFoundException")
    void estudianteInexistente() {
        when(usuarios.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> radar.consultar(99)).isInstanceOf(NotFoundException.class);
    }
}
