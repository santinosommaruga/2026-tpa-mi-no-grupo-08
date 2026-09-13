package ar.edu.utn.frba.ddsi.donaciones.dto.bienes.categoria;

// Esto devuelve el ID que matchea con esa categoria
public record CategoriaResponse(
    Long idCategoria,
    String nombre
) {}
