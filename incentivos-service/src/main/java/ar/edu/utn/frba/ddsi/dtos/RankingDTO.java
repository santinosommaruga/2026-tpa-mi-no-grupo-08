package ar.edu.utn.frba.ddsi.dtos;

import java.time.YearMonth;
import java.util.List;

public record RankingDTO(
        List<DonanteRankingDTO> donantes,
        YearMonth fecha
) {
}
