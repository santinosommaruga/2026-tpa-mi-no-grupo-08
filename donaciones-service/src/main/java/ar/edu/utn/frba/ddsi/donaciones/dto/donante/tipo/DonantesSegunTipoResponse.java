package ar.edu.utn.frba.ddsi.donaciones.dto.donante.tipo;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;

import java.util.List;

public record DonantesSegunTipoResponse(
        String tipoDonante,
        List<DonanteResponse> donantes
) {
}
