package ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.estados;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.NecesidadResponse;

import java.time.LocalDate;
import java.util.List;

public record NecesidadesSegunEstadoResponse(
        String estado,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<NecesidadResponse> necesidades
) {
}
