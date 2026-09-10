package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaResponse;

import java.util.List;

public record DonacionesSegmentadasSegunEstadoResponse(
        String estado,
        List<DonacionSegmentadaResponse> donacionesSegmentadas
) {
}
