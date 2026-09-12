package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import java.time.LocalDate;
import java.util.List;

public record DonacionesSegunBienResponse(
        Long idBien,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<DonacionResponse> donaciones
) {
}
