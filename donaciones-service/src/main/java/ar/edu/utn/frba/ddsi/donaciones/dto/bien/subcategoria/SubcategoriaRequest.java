package ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaRequest;

public record SubcategoriaRequest(
    String nombre,
    CategoriaRequest categoria
) {}
