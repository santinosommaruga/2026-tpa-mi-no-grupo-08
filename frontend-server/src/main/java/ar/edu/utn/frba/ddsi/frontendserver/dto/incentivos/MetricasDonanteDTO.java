package ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos;

// Métricas de un donante (/incentivos-service/donantes/{id}/metricas). categoriaActual: COLABORADOR | SOSTENEDOR | TRANSFORMADOR
public record MetricasDonanteDTO(
        Long idDonante,
        String categoriaActual,
        String periodo,
        long donacionesPeriodo,
        long donacionesTotales,
        long donacionesEntregadasPeriodo,
        long donacionesEntregadasTotales,
        long bienesDonadosTotales,
        long categoriasDeBienesDistintas,
        int misionesCompletadasPeriodo,
        long misionesCompletadasTotales
) {
}
