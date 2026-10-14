package ar.edu.utn.frba.ddsi.dtos;

import ar.edu.utn.frba.ddsi.models.entities.Categoria.TipoCategoria;

import java.time.YearMonth;

public record MetricasDonanteDTO(
        Long idDonante,
        TipoCategoria categoriaActual,
        YearMonth periodo,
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
