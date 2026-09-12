package ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.TipoEstadoSolicitud;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class EstadoSolicitud {
    private Long id;
    private Long idSolicitud;
    private LocalDateTime timestamp;
    private TipoEstadoSolicitud estadoSolicitud;
    private String descripcion;
}
