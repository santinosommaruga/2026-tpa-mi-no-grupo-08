package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.create;

public record CreateItemDonacionRequest (
    Long id,
    Long idBien,
    int cantidad,
    String unidad
) {}
