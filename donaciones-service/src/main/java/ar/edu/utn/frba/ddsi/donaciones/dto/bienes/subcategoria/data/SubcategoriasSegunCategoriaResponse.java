package ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.data;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.categoria.CategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.SubcategoriaResponse;

import java.util.List;
// Esto devuelve las subcategorias que pertenecen a esa categoria
public record SubcategoriasSegunCategoriaResponse(
        CategoriaResponse categoria,
        List<SubcategoriaResponse> subcategorias
) {
}
