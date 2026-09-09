package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.donacionXestado.EstadoDonacionResponse;

import java.time.LocalDateTime;
import java.util.List;

public record CambioEstadoDonacionResponse(
        Long idDonacionSegmentada,
        Long idDonacion,
        String estado,
        LocalDateTime timestamp,
        String descripcionEstado,
        List<EstadoDonacionResponse> estados
) {
}
