package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado;

import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.historial.HistorialEstadoSolicitudResponse;

import java.time.LocalDateTime;

public record CambioEstadoSolicitudResponse(
        Long idEstado,
        Long idSolicitud,
        String estado,
        String descripcion,
        LocalDateTime timestamp,
        HistorialEstadoSolicitudResponse historialEstados
) {
}
