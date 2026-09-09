package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.entregaXdonacion;

import java.time.LocalDate;

public record DonacionesPorEstadoEntregaRequest(
        String estado,
        LocalDate fechaInicio,
        LocalDate fechaFin
)
{}
