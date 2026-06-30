package ar.edu.utn.frba.ddsi.clients.dto;

public record SubcategoriaRemotaDTO(
        Long id,
        String nombre,
        CategoriaRemotaDTO categoria
) {}