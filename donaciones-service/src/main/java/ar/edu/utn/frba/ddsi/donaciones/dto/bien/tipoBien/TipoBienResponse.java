package ar.edu.utn.frba.ddsi.donaciones.dto.bien.tipoBien;

import java.time.LocalDate;
import java.util.List;

public record TipoBienResponse(
        String tipoBien,
        LocalDate fechaVencimiento,
        Boolean usado,
        List<Long> idsBienes
) {
}
