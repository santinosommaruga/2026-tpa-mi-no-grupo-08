package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes;

import java.time.LocalDate;
import java.util.List;

public record SolicitudesSegunEntidadBeneficiariaResponse(
        Long idEntidadBeneficiaria,
        String nombre,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<SolicitudResponse> solicitudes
) {
}
