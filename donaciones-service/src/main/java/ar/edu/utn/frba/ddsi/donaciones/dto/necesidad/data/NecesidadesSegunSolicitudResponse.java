package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;

import java.util.List;

public record NecesidadesSegunSolicitudResponse(
        Long idSolicitud,
        List<NecesidadResponse> necesidades
) {
}
