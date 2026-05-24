package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import java.time.LocalDateTime;
import java.util.List;

public record DonacionResponse(
    Long id,
    Long idDonante,
    LocalDateTime fecha,
    String descripcion,
    List<Long> idsItemDonacion
){
    public DonacionResponse {
        if(fecha == null) fecha = LocalDateTime.now();
    }
}
