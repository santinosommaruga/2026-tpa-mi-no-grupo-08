package ar.edu.utn.frba.ddsi.donaciones.dto.bienes;

import java.util.List;

public record BienesSegunSubcategoriaResponse(
        Long idSubcategoria,
        String nombre,
        List<BienResponse> bienes
) {
}
