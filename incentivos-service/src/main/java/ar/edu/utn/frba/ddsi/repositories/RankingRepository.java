package ar.edu.utn.frba.ddsi.repositories;

import ar.edu.utn.frba.ddsi.models.entities.Ranking.Ranking;

import java.time.YearMonth;

public interface RankingRepository {

    void save(Ranking ranking);

    Ranking obtenerRankingMes(YearMonth fecha);
}
