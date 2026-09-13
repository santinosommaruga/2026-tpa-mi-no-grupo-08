package ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.TipoEstadoSolicitud;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "Estado_Solicitud")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadoSolicitud {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Transient // Para el repositorio en memoria
    private Long idSolicitud;

    private LocalDateTime timestamp;

    @Enumerated(EnumType.STRING)
    private TipoEstadoSolicitud tipoEstadoSolicitud;

    private String descripcion;
}
