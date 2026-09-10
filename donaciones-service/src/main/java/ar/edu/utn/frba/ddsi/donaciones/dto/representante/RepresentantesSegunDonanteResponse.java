package ar.edu.utn.frba.ddsi.donaciones.dto.representante;

import java.util.List;

public record RepresentantesSegunDonanteResponse(
        Long idDonante,
        List<RepresentanteResponse> representantes
) {
}
