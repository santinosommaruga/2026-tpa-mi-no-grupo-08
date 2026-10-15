package ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos;

import java.util.List;

// Los 3 primeros de un mes, para el historial de rankings
public record PodioDTO(MesRankingDTO mes, List<RankingDTO.PosicionRankingDTO> top) {
}
