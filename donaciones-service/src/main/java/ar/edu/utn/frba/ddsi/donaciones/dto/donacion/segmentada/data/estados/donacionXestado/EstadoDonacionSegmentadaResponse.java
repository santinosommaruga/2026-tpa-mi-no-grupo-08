package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.donacionXestado;

import java.time.LocalDateTime;

public record EstadoDonacionSegmentadaResponse(
        Long idEstadoDonacion,
        Long idDonacionSegmentada,
        String estado,
        LocalDateTime timestamp,
        String descripcion
) {
}
