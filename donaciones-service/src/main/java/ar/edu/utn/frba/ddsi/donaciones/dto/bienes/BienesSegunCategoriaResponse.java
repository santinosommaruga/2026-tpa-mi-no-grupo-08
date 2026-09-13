package ar.edu.utn.frba.ddsi.donaciones.dto.bienes;

import java.util.List;

public record BienesSegunCategoriaResponse(
        Long idCategoria,
        String nombre,
        List<BienResponse> bienes
) {
}
