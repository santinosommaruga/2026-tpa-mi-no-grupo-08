package ar.edu.utn.frba.ddsi.DTOs;

import ar.edu.utn.frba.ddsi.models.entities.Entrega.EstadoEntrega;

public record EntregaDTO(
        Long id,
        EstadoEntrega estado
) {
}
