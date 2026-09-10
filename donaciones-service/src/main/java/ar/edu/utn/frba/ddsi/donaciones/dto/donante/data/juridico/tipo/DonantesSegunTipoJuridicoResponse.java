package ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.juridico.tipo;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.juridico.DonanteJuridicoResponse;

import java.util.List;

public record DonantesSegunTipoJuridicoResponse(
        String tipoJuridico,
        List<DonanteJuridicoResponse> donantes
) {
}
