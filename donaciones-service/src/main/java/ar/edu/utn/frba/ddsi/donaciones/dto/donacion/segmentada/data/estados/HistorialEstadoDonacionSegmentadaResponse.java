package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.donacionXestado.EstadoDonacionSegmentadaResponse;

import java.util.List;

public record HistorialEstadoDonacionSegmentadaResponse(
        Long idDonacionSegmentada,
        List<EstadoDonacionSegmentadaResponse> historialEstados
) {}