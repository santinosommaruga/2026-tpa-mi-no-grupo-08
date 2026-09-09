package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.historial;

import java.time.LocalDateTime;

public record HistorialEstadoSolicitudResponse(
        Long id,
        Long idSolicitud,
        LocalDateTime timestamp,
        String estado,
        String descripcion
) {
}
