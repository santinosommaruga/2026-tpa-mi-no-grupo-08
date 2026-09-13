package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.TipoEstadoNecesidad;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "Estado_Necesidad")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadoNecesidad {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Esto es para repositorios en memoria
    @Transient
    private Long idNecesidad;

    private LocalDateTime timestamp;

    @Enumerated(EnumType.STRING)
    private TipoEstadoNecesidad tipoEstadoNecesidad;

    private String descripcion;
}
