package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienResponse;

import java.util.List;

public record ItemDonacionResponse(
    Long id,
    Long idDonacion,
    Long idDonante,
    Long idBien,
    int cantidad,
    String unidad,
    String estado,
    List<HistorialEstadoDonacionResponse> historialEstados
) {}
