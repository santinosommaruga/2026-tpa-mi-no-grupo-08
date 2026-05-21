package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import java.time.LocalDateTime;
import java.util.List;

public record DonacionResponse(
    String id,
    LocalDateTime fecha,
    String descripcion,
    Long idDonante,
    List<Long> idItemDonacion
){}
