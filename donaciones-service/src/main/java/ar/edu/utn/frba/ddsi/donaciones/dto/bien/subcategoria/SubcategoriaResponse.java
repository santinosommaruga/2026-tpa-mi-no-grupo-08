package ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaResponse;

public record SubcategoriaResponse(
    Long idSubcategoria,
    String nombre,
    String unidad,
    CategoriaResponse categoria
) {}
