package ar.edu.utn.frba.ddsi.donaciones.dto.representantes;

import java.util.List;

public record RepresentantesSegunEntidadBeneficiariaResponse(
        Long idRepresentante,
        List<RepresentanteResponse> representantes
) {
}
