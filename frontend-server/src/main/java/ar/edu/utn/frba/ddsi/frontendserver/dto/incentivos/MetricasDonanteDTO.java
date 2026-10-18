package ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos;

// Métricas del donante. categoriaActual: COLABORADOR, SOSTENEDOR o TRANSFORMADOR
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
