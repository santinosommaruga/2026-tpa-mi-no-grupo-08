package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.plazo;

import java.util.List;
// Esta es la respuesta ante un
public record PlazoSolicitudResponse(
        String plazo,
        List<Long> idsSolicitudes
) {
}
