package ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaRequest;

public record SubcategoriaRequest(
    Long idSubcategoria,
    String nombre,
    String unidad,
    CategoriaRequest categoria
) {}
