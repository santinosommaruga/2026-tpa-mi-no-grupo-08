package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada;

import java.time.LocalDate;
import java.util.List;

public record ColeccionDonacionSegmentadaResponse(
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<DonacionSegmentadaResponse> donaciones
) {
}
