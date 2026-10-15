package ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos;

import java.util.List;

// Ranking mensual tal como lo devuelve incentivos-service (/incentivos-service/ranking/{mes})
public record RankingDTO(
        String mes,
        List<PosicionRankingDTO> posiciones
) {
    public record PosicionRankingDTO(Integer posicion, Long idDonante, String nombreUsuario, Integer misionesCompletadas) {
    }
}
