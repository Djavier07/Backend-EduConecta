package co.edu.sena.educonecta.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "curso")
@Getter
@Setter
@NoArgsConstructor
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_curso")
    private Integer id;

    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(nullable = false, length = 30)
    private String grado;

    @Column(nullable = false, length = 30)
    private String jornada;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoCurso estado = EstadoCurso.ACTIVO;
}
