package ar.edu.utn.frba.ddsi.donaciones.dto.bien;

import java.util.List;

public record BienesSegunCategoriaResponse(
        Long idCategoria,
        String nombre,
        List<BienResponse> bienes
) {
}
