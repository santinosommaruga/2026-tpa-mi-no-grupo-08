package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.estadoXsolicitud;

import java.time.LocalDate;

public record SolicitudesSegunEstadoRequest(
        String estado,
        LocalDate fechaInicio,
        LocalDate fechaFin
) {
}
