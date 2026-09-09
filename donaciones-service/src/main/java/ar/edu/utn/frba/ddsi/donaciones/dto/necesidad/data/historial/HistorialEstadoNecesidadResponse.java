package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.historial;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados.necesidadXestado.EstadoNecesidadResponse;

import java.util.List;

public record HistorialEstadoNecesidadResponse(
        Long idNecesidad,
        List<EstadoNecesidadResponse> historialEstados
) {
}
