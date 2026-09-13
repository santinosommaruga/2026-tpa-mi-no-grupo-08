package ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.estados;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.historial.HistorialEstadoNecesidadResponse;

import java.time.LocalDateTime;

public record CambioEstadoNecesidadResponse(
        Long idNecesidad,
        String estado,
        String descripcion,
        LocalDateTime timestamp,
        HistorialEstadoNecesidadResponse historialEstados
)
{}
