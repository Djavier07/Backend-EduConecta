package co.edu.sena.educonecta.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String apellido;

    @Column(nullable = false, unique = true, length = 150)
    private String correo;

    @Column(nullable = false, length = 255)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Rol rol;

    /** Solo para ACUDIENTE: estudiantes a su cargo (tabla acudiente_estudiante). */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "acudiente_estudiante",
            joinColumns = @JoinColumn(name = "id_acudiente"),
            inverseJoinColumns = @JoinColumn(name = "id_estudiante"))
    private Set<Usuario> estudiantes = new HashSet<>();

    public String nombreCompleto() {
        return nombre + " " + apellido;
    }
}
