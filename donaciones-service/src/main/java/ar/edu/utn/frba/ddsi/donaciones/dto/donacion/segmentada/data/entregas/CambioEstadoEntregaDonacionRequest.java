package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas;

import java.util.List;

public record CambioEstadoEntregaDonacionRequest(
        Long idDonacionSegmentada,
        String estado,
        String descripcionEstado,
        List<String> fotos,
        String personaQueRecibio
) {}
