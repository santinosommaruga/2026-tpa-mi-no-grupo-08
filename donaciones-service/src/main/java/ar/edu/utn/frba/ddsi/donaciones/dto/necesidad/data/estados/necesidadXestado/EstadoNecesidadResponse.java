package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados.necesidadXestado;

import java.time.LocalDateTime;

public record EstadoNecesidadResponse(
        Long idEstadoNecesidad,
        Long idNecesidad,
        String estado,
        String descripcion,
        LocalDateTime timestamp
) {
}
