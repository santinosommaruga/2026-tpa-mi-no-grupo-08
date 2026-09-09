package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.solicitudXestado;

import java.time.LocalDateTime;

public record EstadoSolicitudResponse(
        Long id,
        Long idSolicitud,
        LocalDateTime timestamp,
        String estado,
        String descripcion
) {
}
