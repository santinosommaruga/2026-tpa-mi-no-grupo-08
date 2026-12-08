package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.TipoEstadoDonacion;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "estado_donacion_segmentada")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadoDonacionSegmentada {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Esto es para el repo de memoria
    @Transient
    private Long idDonacionSegmentada;

    @Enumerated(EnumType.STRING)
    private TipoEstadoDonacion estado;

    private LocalDateTime timestamp;
    private String descripcion;
}