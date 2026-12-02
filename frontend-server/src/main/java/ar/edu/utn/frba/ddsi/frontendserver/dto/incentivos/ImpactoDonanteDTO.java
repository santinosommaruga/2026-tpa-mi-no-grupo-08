package ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos;

import java.util.List;

// Panel de impacto que devuelve incentivos. posicionRanking y mesRanking ("2026-10") son null si no está en ningún ranking
public record ImpactoDonanteDTO(
        Long idDonante,
        long donacionesTotales,
        long donacionesEntregadas,
        long organizacionesAsistidas,
        long bienesDonados,
        long insigniasObtenidas,
        Integer posicionRanking,
        String mesRanking,
        List<ImpactoMensualDTO> evolucion
) {
}
