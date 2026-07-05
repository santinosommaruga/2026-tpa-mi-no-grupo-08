package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;

import java.time.LocalDate;
import java.util.List;

public record DonacionResponse(
    Long id,
    DonanteResponse donante,
    LocalDate fecha,
    String descripcion
) {}
