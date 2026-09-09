package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.donacionXentrega.EstadoEntregaDonacionResponse;

import java.util.List;

public record HistorialEstadoEntregaDonacionResponse(
        Long idDonacionSegmentada,
        List<EstadoEntregaDonacionResponse> historialEstadoEntregas
) {
}
