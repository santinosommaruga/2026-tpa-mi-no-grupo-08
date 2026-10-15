package ar.edu.utn.frba.ddsi.repositories;

import ar.edu.utn.frba.ddsi.models.entities.Ranking.PosicionRanking;
import ar.edu.utn.frba.ddsi.models.entities.Ranking.Ranking;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public interface RankingRepository {

    void save(Ranking ranking);

    Ranking obtenerRankingMes(YearMonth fecha);

    List<YearMonth> mesesConRanking();

    Optional<PosicionRanking> posicionDelDonante(YearMonth fecha, Long idDonante);
}
