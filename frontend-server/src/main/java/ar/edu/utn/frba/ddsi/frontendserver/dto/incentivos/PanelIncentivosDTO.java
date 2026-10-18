package ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos;

import java.util.List;

// Datos de la pantalla de incentivos. Lo de la misión queda en null si ya completó todas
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
