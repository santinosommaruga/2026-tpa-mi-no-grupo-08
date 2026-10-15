package ar.edu.utn.frba.ddsi.services;

import ar.edu.utn.frba.ddsi.models.entities.Ranking.PosicionRanking;
import ar.edu.utn.frba.ddsi.models.entities.Ranking.Ranking;

import java.time.YearMonth;
import java.util.List;

public interface RankingService {
    Ranking obtenerRankingMensual(YearMonth fecha);
    Ranking calcularRankingMensual(YearMonth fecha);
    Ranking calcularRankingDelMesAnterior();
    Ranking obtenerTopTres(YearMonth fecha);
    List<YearMonth> mesesConRanking();
    PosicionRanking posicionDelDonante(YearMonth fecha, Long idDonante);
}
