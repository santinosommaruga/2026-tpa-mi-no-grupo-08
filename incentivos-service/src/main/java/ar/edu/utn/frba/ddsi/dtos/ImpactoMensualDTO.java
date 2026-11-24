package ar.edu.utn.frba.ddsi.dtos;

import java.time.YearMonth;

// Un mes del gráfico de evolución: donaciones hechas y donaciones que llegaron a una entidad
public record ImpactoMensualDTO(
        YearMonth mes,
        long donaciones,
        long entregadas
) {
}
