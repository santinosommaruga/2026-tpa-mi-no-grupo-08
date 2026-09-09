package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.historial;

import java.time.LocalDateTime;

public record HistorialEstadoNecesidadResponse(
        Long id,
        Long idNecesidad,
        LocalDateTime timestamp,
        String estado,
        String descripcion
) {
}
