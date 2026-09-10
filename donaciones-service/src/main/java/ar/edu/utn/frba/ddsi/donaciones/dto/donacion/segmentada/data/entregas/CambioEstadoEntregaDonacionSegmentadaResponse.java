package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.donacionXentrega.EstadoEntregaDonacionSegmentadaResponse;

import java.time.LocalDateTime;
import java.util.List;

public record CambioEstadoEntregaDonacionSegmentadaResponse(
        Long idDonacionSegmentada,
        Long idDonacion,
        String estado,
        String descripcionEstado,
        List<String> fotos,
        String personaQueRecibio,
        LocalDateTime timestamp,
        List<EstadoEntregaDonacionSegmentadaResponse> historialEstados
) {
}
