package ar.edu.utn.frba.ddsi.donaciones.dto.necesidades;

import java.time.LocalDate;
import java.util.List;

public record ColeccionNecesidadesResponse(
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<NecesidadResponse> necesidades
) {
}
