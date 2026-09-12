package ar.edu.utn.frba.ddsi.donaciones.dto.bienes;

import java.util.List;

public record ColeccionBienesResponse(
        List<BienResponse> bienes
) {
}
