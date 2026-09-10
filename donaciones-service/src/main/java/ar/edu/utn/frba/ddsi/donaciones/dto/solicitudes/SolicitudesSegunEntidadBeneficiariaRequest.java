package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes;

import java.time.LocalDate;

public record SolicitudesSegunEntidadBeneficiariaRequest(
        LocalDate fechaInicio,
        LocalDate fechaFin
) {
}
