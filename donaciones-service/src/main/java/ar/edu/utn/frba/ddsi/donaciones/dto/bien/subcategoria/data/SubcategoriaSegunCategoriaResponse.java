package ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.data;

import java.util.List;
// Esto devuelve las subcategorias que pertenecen a esa categoria
public record SubcategoriaSegunCategoriaResponse(
        String categoria,
        List<Long> idsSubcategorias
) {
}
