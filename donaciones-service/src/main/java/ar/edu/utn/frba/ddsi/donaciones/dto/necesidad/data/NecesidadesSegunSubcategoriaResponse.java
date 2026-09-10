package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;

import java.time.LocalDate;
import java.util.List;

public record NecesidadesSegunSubcategoriaResponse(
        Long idSubcategoria,
        String subcategoria,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<NecesidadResponse> necesidades
) {
}
