package ar.edu.utn.frba.ddsi.donaciones.dto.bien.tipoBien;

import java.time.LocalDate;

public record BienesSegunTipoBienRequest(
        String tipoBien,
        LocalDate fechaVencimiento,
        Boolean usado
) {
}
