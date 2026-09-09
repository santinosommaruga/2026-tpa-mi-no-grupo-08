package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados;

import java.util.List;

public record EstadoNecesidadResponse(
        String estado,
        List<Long> ids
) {
}
