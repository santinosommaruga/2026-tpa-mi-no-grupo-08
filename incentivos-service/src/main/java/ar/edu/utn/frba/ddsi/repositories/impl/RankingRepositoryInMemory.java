package ar.edu.utn.frba.ddsi.repositories.impl;

import ar.edu.utn.frba.ddsi.models.entities.Ranking.Ranking;
import ar.edu.utn.frba.ddsi.repositories.RankingRepository;
import org.springframework.stereotype.Repository;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Repository
public class RankingRepositoryInMemory implements RankingRepository {

    List<Ranking> rankings = new ArrayList<>();

    @Override
    public void save(Ranking ranking) {
        rankings.add(ranking);
    }

    @Override
    public Ranking obtenerRankingMes(YearMonth fecha) {
        return rankings.stream().filter(r->r.getFechaRanking().equals(fecha)).findFirst().orElseThrow(() -> new RuntimeException("Este mes no tiene ranking"));
    }
}
