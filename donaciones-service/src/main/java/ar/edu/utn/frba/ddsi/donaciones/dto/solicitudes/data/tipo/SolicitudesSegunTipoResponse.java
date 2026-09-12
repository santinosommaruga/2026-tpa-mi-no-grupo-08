package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.tipo;

import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudResponse;

import java.time.LocalDate;
import java.util.List;
// Esto seria la respuesta ante un GET /solicitudes/{tipo}
public record SolicitudesSegunTipoResponse(
        String tipo,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<SolicitudResponse> solicitudes
) {
}
