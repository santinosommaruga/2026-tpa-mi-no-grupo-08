package ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.categoria.CategoriaResponse;

public record SubcategoriaResponse(
    Long idSubcategoria,
    CategoriaResponse categoriaResponse,
    String nombre,
    String unidad
) {}
