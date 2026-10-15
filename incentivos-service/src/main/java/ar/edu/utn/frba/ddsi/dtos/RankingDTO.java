package ar.edu.utn.frba.ddsi.dtos;

import java.util.List;

public record RankingDTO(
        String mes,
        List<PosicionRankingDTO> posiciones
) {
}
