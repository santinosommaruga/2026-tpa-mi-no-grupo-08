package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados.estadoXNecesidad;

import java.util.List;

public record NecesidadesPorEstadoResponse(
        String estado,
        List<Long> idsNecesidades
) {
}
