package ar.edu.utn.frba.ddsi.clients.dto;

public record SubcategoriaRemotaDTO(
        Long idSubcategoria,
        CategoriaRemotaDTO categoriaResponse,
        String nombre,
        String unidad
) {}
