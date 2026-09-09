package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.donacionXestado.EstadoDonacionResponse;

import java.util.List;

public record HistorialEstadoDonacionResponse(
        Long idDonacionSegmentada,
        List<EstadoDonacionResponse> historialEstados
) {}