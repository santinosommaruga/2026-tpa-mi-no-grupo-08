package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados.estadoXNecesidad;

import java.time.LocalDate;

public record NecesidadesPorEstadoRequest(
        String estado,
        LocalDate fechaInicio,
        LocalDate fechaFin
) {
}
