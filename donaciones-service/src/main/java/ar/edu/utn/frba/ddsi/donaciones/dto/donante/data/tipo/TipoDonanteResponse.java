package ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.tipo;

import java.util.List;

public record TipoDonanteResponse(
        String tipoDonante,
        List<Long> idDonantes
) {
}
