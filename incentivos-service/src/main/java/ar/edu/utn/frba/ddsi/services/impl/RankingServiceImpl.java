package ar.edu.utn.frba.ddsi.services.impl;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Ranking.Ranking;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.repositories.RankingRepository;
import ar.edu.utn.frba.ddsi.services.RankingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;

@Service
public class RankingServiceImpl implements RankingService {
    DonanteRepository donanteRepository;
    RankingRepository rankingRepository;

    public RankingServiceImpl(DonanteRepository donanteRepository,  RankingRepository rankingRepository){
        this.donanteRepository = donanteRepository;
        this.rankingRepository = rankingRepository;
    }

    @Override

    @Transactional(readOnly = true)
    public Ranking obtenerRankingMensual(YearMonth fecha) {
        return rankingRepository.obtenerRankingMes(fecha);
    }

    @Override

    @Transactional
    public Ranking calcularRankingMensual() {
        YearMonth mes = YearMonth.now();
        List<Donante> donantesDesordenados = donanteRepository.findAll();
        List<Donante> donantesOrdenados = donantesDesordenados.stream()
                                        .sorted(Comparator
                                        .comparingInt((Donante d) -> d.cantidadMisionesCompletadasEnElMes(mes))
                                        .reversed())
                                        .toList();
        Ranking ranking = new Ranking(donantesOrdenados,mes);
        rankingRepository.save(ranking);

        return ranking;
    }

    @Override

    @Transactional(readOnly = true)
    public Ranking obtenerTopTres(YearMonth fecha) {

        List<Donante> top3Donantes = rankingRepository.obtenerRankingMes(fecha).getDonantes().stream().limit(3).toList();
        return new Ranking(top3Donantes,fecha);
    }


}
