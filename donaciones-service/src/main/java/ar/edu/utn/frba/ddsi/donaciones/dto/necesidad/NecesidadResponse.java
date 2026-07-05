package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienResponse;

public record NecesidadResponse(
    Long id,
    Long idSolicitud,
    Long idBien,
    int cantidad,
    String unidad
){}
