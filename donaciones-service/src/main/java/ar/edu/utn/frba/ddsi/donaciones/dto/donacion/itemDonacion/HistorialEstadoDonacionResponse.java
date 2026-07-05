package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion;

import java.time.LocalDateTime;

public record HistorialEstadoDonacionResponse(
        String estado,
        LocalDateTime fechaHora,
        String justificacion
) {}