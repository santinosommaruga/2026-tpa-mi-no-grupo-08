package ar.edu.utn.frba.ddsi.donaciones.dto.bien;

import java.util.List;

public record ColeccionBienesResponse(
        List<BienResponse> bienes
) {
}
