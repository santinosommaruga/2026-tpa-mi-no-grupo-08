package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import java.time.LocalDateTime;

public record GetDonacionResponse(
    String id,
    LocalDateTime fecha,
    String descripcion,
    Long idDonante
){}
