package ar.edu.utn.frba.ddsi.dtos;

import java.time.YearMonth;
import java.util.List;

// Panel de impacto del perfil del donante. posicionRanking y mesRanking son null si no aparece en ningún ranking
public record ImpactoDonanteDTO(
        Long idDonante,
        long donacionesTotales,
        long donacionesEntregadas,
        long organizacionesAsistidas,
        long bienesDonados,
        long insigniasObtenidas,
        Integer posicionRanking,
        YearMonth mesRanking,
        List<ImpactoMensualDTO> evolucion
) {
}
