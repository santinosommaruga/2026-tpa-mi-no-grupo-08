package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados.estadoXNecesidad;

import java.util.List;

public record NecesidadesSegunEstadoResponse(
        String estado,
        List<Long> idsNecesidades
) {
}
