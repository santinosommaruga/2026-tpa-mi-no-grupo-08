package ar.edu.utn.frba.ddsi.donaciones.dto.bienes.categoria;

import java.util.List;

public record ColeccionCategoriasResponse(
        List<CategoriaResponse> categorias
) {
}
