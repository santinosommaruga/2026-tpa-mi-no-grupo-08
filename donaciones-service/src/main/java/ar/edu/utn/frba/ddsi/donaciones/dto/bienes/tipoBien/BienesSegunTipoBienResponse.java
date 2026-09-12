package ar.edu.utn.frba.ddsi.donaciones.dto.bienes.tipoBien;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.BienResponse;

import java.time.LocalDate;
import java.util.List;

public record BienesSegunTipoBienResponse(
        String tipoBien,
        LocalDate fechaVencimiento,
        Boolean usado,
        List<BienResponse> bienes
) {
}
