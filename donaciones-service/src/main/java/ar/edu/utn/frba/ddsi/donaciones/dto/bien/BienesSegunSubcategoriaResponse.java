package ar.edu.utn.frba.ddsi.donaciones.dto.bien;

import java.util.List;

public record BienesSegunSubcategoriaResponse(
        Long idSubcategoria,
        String nombre,
        List<BienResponse> bienes
) {
}
