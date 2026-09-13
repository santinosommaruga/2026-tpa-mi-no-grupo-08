package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.estadoXdonacion;

import java.time.LocalDate;

public record DonacionesPorEstadoRequest(
        String estado,
        LocalDate fechaInicio,
        LocalDate fechaFin
) {
}
