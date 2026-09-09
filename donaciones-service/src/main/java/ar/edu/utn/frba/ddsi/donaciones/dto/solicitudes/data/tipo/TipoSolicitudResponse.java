package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.tipo;

import java.util.List;
// Esto seria la respuesta ante un GET /solicitudes/{tipo}
public record TipoSolicitudResponse(
        String tipo,
        List<Long> ids
) {
}
