package ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class EstadoSolicitud {
    private Long id;
    private Long idSolicitud;
    private LocalDateTime timestamp;
    private ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.EstadoSolicitud estadoSolicitud;
    private String descripcion;
}
