package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaResponse;

import java.time.LocalDate;
import java.util.List;

public record DonacionesSegmentadasSegunBienResponse(
        Long idBien,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<DonacionSegmentadaResponse> donacionesSegmentadas
) {
}
