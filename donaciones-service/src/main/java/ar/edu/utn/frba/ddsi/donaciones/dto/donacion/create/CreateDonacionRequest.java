package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.create;

import java.time.LocalDate;
import java.util.List;

public record CreateDonacionRequest(
        Long id,
        Long idDonante,
        String descripcion,
        List<Long> donaciones,
        LocalDate fecha
) {
    public CreateDonacionRequest {
        if(fecha == null) fecha = LocalDate.now();
    }
}
