package ar.edu.utn.frba.ddsi.donaciones.dto.representantes;

import java.util.List;

public record ColeccionRepresentantesResponse(
        List<RepresentanteResponse> representantes
) {
}
