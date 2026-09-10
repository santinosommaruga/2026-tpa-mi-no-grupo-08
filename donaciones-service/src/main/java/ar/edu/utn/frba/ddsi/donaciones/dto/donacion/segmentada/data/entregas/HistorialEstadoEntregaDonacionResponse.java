package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.donacionXentrega.EstadoEntregaDonacionSegmentadaResponse;

import java.util.List;

public record HistorialEstadoEntregaDonacionResponse(
        Long idDonacionSegmentada,
        List<EstadoEntregaDonacionSegmentadaResponse> historialEstadoEntregas
) {
}
