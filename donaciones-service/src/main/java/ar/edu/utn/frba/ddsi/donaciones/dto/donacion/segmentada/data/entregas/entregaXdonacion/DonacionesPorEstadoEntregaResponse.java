package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.entregaXdonacion;

import java.util.List;

public record DonacionesPorEstadoEntregaResponse(
        String estado,
        List<Long> idsDonacionesSegmentadas
) {}
