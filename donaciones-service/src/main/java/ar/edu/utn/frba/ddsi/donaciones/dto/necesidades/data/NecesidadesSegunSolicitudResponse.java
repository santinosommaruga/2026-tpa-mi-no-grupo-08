package ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.NecesidadResponse;

import java.util.List;

public record NecesidadesSegunSolicitudResponse(
        Long idSolicitud,
        List<NecesidadResponse> necesidades
) {
}
