package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.update;

import java.time.LocalDate;
import java.util.List;

public record UpdateDonacionRequest(
        Long idDonante,
        String descripcion,
        List<Long> donaciones,
        LocalDate fechaDonacion
) {}