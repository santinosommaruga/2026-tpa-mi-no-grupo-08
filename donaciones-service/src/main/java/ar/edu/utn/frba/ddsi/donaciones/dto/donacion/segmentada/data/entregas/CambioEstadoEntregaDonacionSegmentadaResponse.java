package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.donacionXentrega.EstadoEntregaDonacionSegmentadaResponse;

import java.time.LocalDateTime;
import java.util.List;

public record CambioEstadoEntregaDonacionSegmentadaResponse(
        Long idEstado,
        Long idDonacionSegmentada,
        Long idDonacion,
        Long idCamion,
        String estado,
        String descripcionEstado,
        List<String> fotos,
        String personaQueRecibio,
        LocalDateTime timestamp,
        HistorialEstadoEntregaDonacionSegmentadaResponse historialEstados
) {
}
