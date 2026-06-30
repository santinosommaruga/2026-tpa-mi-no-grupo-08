package ar.edu.utn.frba.ddsi.clients.dto;

public record ItemDonacionRemotoDTO(
        Long id,
        int cantidad,
        BienRemotoDTO bien
) {}