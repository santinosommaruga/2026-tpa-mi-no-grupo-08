package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.plazo;

import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudResponse;

import java.time.LocalDate;
import java.util.List;
// Esta es la respuesta ante un
public record SolicitudesSegunPlazoResponse(
        String plazo,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<SolicitudResponse> solicitudes
) {
}
