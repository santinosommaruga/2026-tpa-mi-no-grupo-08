package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.donacionXestado.EstadoDonacionSegmentadaResponse;

import java.time.LocalDateTime;
import java.util.List;

public record CambioEstadoDonacionSegmentadaResponse(
        Long idDonacionSegmentada,
        Long idDonacion,
        String estado,
        LocalDateTime timestamp,
        String descripcionEstado,
        List<EstadoDonacionSegmentadaResponse> estados
) {
}
