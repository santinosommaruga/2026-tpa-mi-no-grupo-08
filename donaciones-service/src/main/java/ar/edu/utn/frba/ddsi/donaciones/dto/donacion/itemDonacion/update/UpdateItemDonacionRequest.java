package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.update;

public record UpdateItemDonacionRequest (
    Long idBien,
    int cantidad,
    String unidad,
    String estado
) {}
