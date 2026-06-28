package ar.edu.utn.frba.ddsi.services;

import ar.edu.utn.frba.ddsi.models.entities.Ranking.Ranking;

import java.time.YearMonth;

public interface RankingService {
    Ranking obtenerRankingMensual(YearMonth fecha);
    Ranking calcularRankingMensual();
    Ranking obtenerTopTres(YearMonth fecha);
}
