package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.donacionXentrega;

import java.time.LocalDateTime;
import java.util.List;

public record EstadoEntregaDonacionSegmentadaResponse(
        Long idEstadoEntregaDonacion,
        Long idDonacionSegmentada,
        Long idCamion,
        String estado,
        String descripcion,
        List<String> fotos,
        String personaQueRecibio,
        LocalDateTime timestamp
) {
}
