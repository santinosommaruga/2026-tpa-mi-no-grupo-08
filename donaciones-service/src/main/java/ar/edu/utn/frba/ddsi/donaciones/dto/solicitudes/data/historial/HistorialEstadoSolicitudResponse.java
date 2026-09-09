package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.historial;

import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.solicitudXestado.EstadoSolicitudResponse;

import java.time.LocalDateTime;
import java.util.List;

public record HistorialEstadoSolicitudResponse(
        Long idSolicitud,
        List<EstadoSolicitudResponse> historialEstados
) {
}
