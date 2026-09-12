package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.historial;

import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.EstadoSolicitudResponse;

import java.util.List;

public record HistorialEstadoSolicitudResponse(
        Long idSolicitud,
        List<EstadoSolicitudResponse> historialEstados
) {
}
