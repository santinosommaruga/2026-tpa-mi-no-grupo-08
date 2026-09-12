package ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.historial;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.estados.EstadoNecesidadResponse;

import java.util.List;

public record HistorialEstadoNecesidadResponse(
        Long idNecesidad,
        List<EstadoNecesidadResponse> historialEstados
) {
}
