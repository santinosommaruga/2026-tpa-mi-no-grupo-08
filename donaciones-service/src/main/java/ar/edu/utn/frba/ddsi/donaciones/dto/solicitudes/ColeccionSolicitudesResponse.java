package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes;

import java.time.LocalDate;
import java.util.List;

public record ColeccionSolicitudesResponse(
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<SolicitudResponse> solicitudes
) {
}
