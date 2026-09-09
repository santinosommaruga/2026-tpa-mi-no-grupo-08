package ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.juridico.tipo;

import java.util.List;

public record TipoDonanteJuridicoResponse(
        String tipoJuridico,
        List<Long> idsDonantes
) {
}
