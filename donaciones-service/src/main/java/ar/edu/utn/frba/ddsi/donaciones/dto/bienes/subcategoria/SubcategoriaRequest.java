package ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.categoria.CategoriaRequest;

public record SubcategoriaRequest(
    Long idSubcategoria,
    CategoriaRequest categoriaRequest,
    String nombre,
    String unidad
) {}
