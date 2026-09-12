package ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria;

import java.util.List;

public record ColeccionSubcategoriasResponse(
        List<SubcategoriaResponse> subcategorias
) {
}
