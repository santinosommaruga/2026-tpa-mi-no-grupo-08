package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados.estadoXNecesidad;

import java.time.LocalDate;

public record NecesidadesSegunEstadoRequest(
        String estado,
        LocalDate fechaInicio,
        LocalDate fechaFin
) {
}
