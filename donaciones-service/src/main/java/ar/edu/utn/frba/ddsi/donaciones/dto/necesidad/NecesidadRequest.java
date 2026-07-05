package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienRequest;

public record NecesidadRequest(
        Long id,
        Long idSolicitud,
        BienRequest bien,
        int cantidad,
        String unidad
)
{}
