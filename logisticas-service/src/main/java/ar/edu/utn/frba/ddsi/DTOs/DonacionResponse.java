package ar.edu.utn.frba.ddsi.DTOs;

import java.time.LocalDate;

public record DonacionResponse(
    Long id,
    Long donanteId,
    LocalDate fecha,
    String descripcion
) {}