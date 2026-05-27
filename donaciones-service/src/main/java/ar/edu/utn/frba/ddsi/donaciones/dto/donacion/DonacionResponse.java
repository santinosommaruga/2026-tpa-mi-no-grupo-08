package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import java.time.LocalDate;
import java.util.List;

public record DonacionResponse(
    Long id,
    Long idDonante,
    LocalDate fecha,
    String descripcion,
    List<Long> donaciones
) {}
