package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado;

import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.solicitudXestado.EstadoSolicitudResponse;

import java.time.LocalDateTime;
import java.util.List;

public record CambioEstadoSolicitudResponse(
        Long idSolicitud,
        String estado,
        String descripcion,
        LocalDateTime timestamp,
        List<EstadoSolicitudResponse> estados
) {
}
