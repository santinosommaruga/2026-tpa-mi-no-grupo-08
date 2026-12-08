package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.TipoEstadoDonacion;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "estado_entrega_donacion_segmentada")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadoEntregaDonacionSegmentada {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Esto es para el repo de memoria
    @Transient
    private Long idDonacionSegmentada;

    private Long idCamion; // ID escalar normal (sin relación FK)

    @Enumerated(EnumType.STRING)
    private TipoEstadoDonacion estado;

    private String descripcion;

    @ElementCollection
    @CollectionTable(name = "estado_entrega_fotos", joinColumns = @JoinColumn(name = "estado_entrega_id"))
    @Column(name = "foto_url")
    private List<String> fotosEvidencia;

    private String personaQueRecibio;
    private LocalDateTime timestamp;
}
