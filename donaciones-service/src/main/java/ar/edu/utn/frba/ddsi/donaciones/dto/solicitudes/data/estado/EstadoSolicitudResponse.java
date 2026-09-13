package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado;

import java.time.LocalDateTime;

public record EstadoSolicitudResponse(
        Long idSolicitud,
        Long idEstado,
        LocalDateTime timestamp,
        String estado,
        String descripcion
) {
}
