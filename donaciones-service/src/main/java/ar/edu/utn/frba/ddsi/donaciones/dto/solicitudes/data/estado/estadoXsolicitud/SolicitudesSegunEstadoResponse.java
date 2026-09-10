package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.estadoXsolicitud;

import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudResponse;

import java.util.List;

public record SolicitudesSegunEstadoResponse(
        String estado,
        List<SolicitudResponse> solicitudes

) {
}
