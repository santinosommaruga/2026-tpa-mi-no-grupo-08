package ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos;

import java.util.List;

/**
 * Lo que muestra la pantalla de incentivos del donante.
 * misionActual / nombreMision / descripcionMision / iconoMision son null si ya completó todas las misiones.
 */
public record PanelIncentivosDTO(
        MetricasDonanteDTO metricas,
        MisionActualDTO misionActual,
        String nombreMision,
        String descripcionMision,
        String iconoMision,
        List<MisionCompletadaDTO> misionesCompletadas,
        boolean insigniasVisibles
) {
}
