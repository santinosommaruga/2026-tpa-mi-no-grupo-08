package ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.data;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaResponse;

import java.util.List;
// Esto devuelve las subcategorias que pertenecen a esa categoria
public record SubcategoriasSegunCategoriaResponse(
        Long idCategoria,
        String categoria,
        List<SubcategoriaResponse> subcategorias
) {
}
