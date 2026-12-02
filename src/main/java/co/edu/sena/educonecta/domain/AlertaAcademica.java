package co.edu.sena.educonecta.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Dato persistente de negocio. Las filas las inserta el trigger
 * trigger_actualizar_radar; desde la aplicación solo se consultan y se cambia su estado.
 */
@Entity
@Table(name = "alerta_academica")
@Getter
@Setter
@NoArgsConstructor
public class AlertaAcademica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_alerta")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @Column(name = "tipo_alerta", nullable = false, length = 50)
    private String tipoAlerta;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private NivelAlerta nivel;

    @Column(nullable = false, columnDefinition = "text")
    private String mensaje;

    @Column(name = "fecha_generado", nullable = false)
    private LocalDateTime fechaGenerado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoAlerta estado = EstadoAlerta.PENDIENTE;
}
