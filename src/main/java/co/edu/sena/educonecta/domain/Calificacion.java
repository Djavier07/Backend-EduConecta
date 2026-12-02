package co.edu.sena.educonecta.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "calificacion")
@Getter
@Setter
@NoArgsConstructor
public class Calificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_calificacion")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_asignatura")
    private Asignatura asignatura;

    /** RN06: entre 0 y 5 (también validado por CHECK en la base de datos). */
    @Column(nullable = false, precision = 3, scale = 2)
    private BigDecimal nota;

    @Column(name = "tipo_evaluacion", nullable = false, length = 50)
    private String tipoEvaluacion;

    @Column(nullable = false)
    private LocalDate fecha = LocalDate.now();

    @Column(columnDefinition = "text")
    private String observacion;
}
