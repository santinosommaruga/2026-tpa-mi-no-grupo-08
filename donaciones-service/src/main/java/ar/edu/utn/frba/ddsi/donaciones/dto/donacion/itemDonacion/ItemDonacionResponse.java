package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion;

public record ItemDonacionResponse(
    Long id,
    Long idBien,
    int cantidad,
    String unidad,
    String estado
) {}
