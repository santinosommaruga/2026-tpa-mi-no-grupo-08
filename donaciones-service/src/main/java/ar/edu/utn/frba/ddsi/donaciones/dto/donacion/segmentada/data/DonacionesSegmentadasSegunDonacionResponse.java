package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaResponse;

import java.util.List;

public record DonacionesSegmentadasSegunDonacionResponse(
        Long idDonacion,
        List<DonacionSegmentadaResponse> donacionesSegmentadas
) {
}
