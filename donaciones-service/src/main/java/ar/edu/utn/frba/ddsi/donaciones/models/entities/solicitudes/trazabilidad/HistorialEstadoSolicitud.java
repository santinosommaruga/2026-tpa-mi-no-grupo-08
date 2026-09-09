package ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.EstadoSolicitud;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class HistorialEstadoSolicitud {
    private Long id;
    private Long idSolicitud;
    private LocalDateTime timestamp;
    private EstadoSolicitud estadoSolicitud;
    private String descripcion;
}
