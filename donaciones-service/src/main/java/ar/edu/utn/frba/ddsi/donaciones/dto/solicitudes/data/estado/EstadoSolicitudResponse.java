package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado;

import java.util.List;

public record EstadoSolicitudResponse(
        String estado,
        List<Long> ids
) {
}
