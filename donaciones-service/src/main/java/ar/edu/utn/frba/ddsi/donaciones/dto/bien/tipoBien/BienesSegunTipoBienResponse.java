package ar.edu.utn.frba.ddsi.donaciones.dto.bien.tipoBien;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienResponse;

import java.time.LocalDate;
import java.util.List;

public record BienesSegunTipoBienResponse(
        String tipoBien,
        LocalDate fechaVencimiento,
        Boolean usado,
        List<BienResponse> bienes
) {
}
