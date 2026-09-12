package ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.estados;

import java.time.LocalDateTime;

public record EstadoNecesidadResponse(
        Long idEstado,
        Long idNecesidad,
        LocalDateTime timestamp,
        String estado,
        String descripcion
) {
}
