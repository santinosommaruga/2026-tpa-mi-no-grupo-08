package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado;

import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudResponse;

import java.time.LocalDate;
import java.util.List;

public record SolicitudesSegunEstadoResponse(
        String estado,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<SolicitudResponse> solicitudes

) {
}
