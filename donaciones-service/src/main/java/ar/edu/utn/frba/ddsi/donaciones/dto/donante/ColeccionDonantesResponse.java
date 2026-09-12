package ar.edu.utn.frba.ddsi.donaciones.dto.donante;

import java.time.LocalDate;
import java.util.List;

public record ColeccionDonantesResponse(
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<DonanteResponse> donantes
) {
}
