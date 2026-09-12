package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados;

import java.time.LocalDateTime;

public record CambioEstadoDonacionSegmentadaResponse(
        Long idEstado,
        Long idDonacionSegmentada,
        Long idDonacion,
        String estado,
        LocalDateTime timestamp,
        String descripcionEstado,
        HistorialEstadoDonacionSegmentadaResponse estados
) {
}
