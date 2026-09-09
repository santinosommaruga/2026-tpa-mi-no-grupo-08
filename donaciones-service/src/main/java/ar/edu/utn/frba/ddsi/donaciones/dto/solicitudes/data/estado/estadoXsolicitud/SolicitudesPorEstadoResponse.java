package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.estadoXsolicitud;

import java.util.List;

public record SolicitudesPorEstadoResponse(
        String estado,
        List<Long> idsSolicitudes
) {
}
