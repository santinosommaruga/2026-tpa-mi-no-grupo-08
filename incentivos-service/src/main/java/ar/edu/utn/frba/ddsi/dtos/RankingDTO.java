package ar.edu.utn.frba.ddsi.dtos;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;

import java.time.YearMonth;
import java.util.List;

public record RankingDTO(
        List<DonanteRankingDTO> donantes,
        YearMonth fecha
) {
}
