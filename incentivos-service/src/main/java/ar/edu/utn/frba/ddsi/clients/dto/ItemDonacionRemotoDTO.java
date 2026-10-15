package ar.edu.utn.frba.ddsi.clients.dto;

public record ItemDonacionRemotoDTO(
        Long idItemDonacion,
        Long idBien,
        Double cantidad
) {}
