package ar.edu.utn.frba.ddsi.services.impl;

import ar.edu.utn.frba.ddsi.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.models.entities.Ranking.PosicionRanking;
import ar.edu.utn.frba.ddsi.models.entities.Ranking.Ranking;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.repositories.RankingRepository;
import ar.edu.utn.frba.ddsi.services.RankingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

@Service
public class RankingServiceImpl implements RankingService {
    private final DonanteRepository donanteRepository;
    private final RankingRepository rankingRepository;
    private final ZoneId zona;

    public RankingServiceImpl(DonanteRepository donanteRepository, RankingRepository rankingRepository,
                              @Value("${incentivos.ranking.zona}") String zona) {
        this.donanteRepository = donanteRepository;
        this.rankingRepository = rankingRepository;
        this.zona = ZoneId.of(zona);
    }

    @Override
    @Transactional(readOnly = true)
    public Ranking obtenerRankingMensual(YearMonth fecha) {
        return rankingRepository.obtenerRankingMes(fecha);
    }

    @Override
    @Transactional
    public Ranking calcularRankingMensual(YearMonth fecha) {
        Ranking ranking = Ranking.calcular(fecha, donanteRepository.findAll());
        rankingRepository.save(ranking);
        return ranking;
    }

    @Override
    @Scheduled(cron = "${incentivos.ranking.cron}", zone = "${incentivos.ranking.zona}")
    @Transactional
    public Ranking calcularRankingDelMesAnterior() {
        return calcularRankingMensual(YearMonth.now(zona).minusMonths(1));
    }

    @Override
    @Transactional(readOnly = true)
    public Ranking obtenerTopTres(YearMonth fecha) {
        return rankingRepository.obtenerRankingMes(fecha).primeros(3);
    }

    @Override
    @Transactional(readOnly = true)
    public List<YearMonth> mesesConRanking() {
        return rankingRepository.mesesConRanking();
    }

    @Override
    @Transactional(readOnly = true)
    public PosicionRanking posicionDelDonante(YearMonth fecha, Long idDonante) {
        return rankingRepository.posicionDelDonante(fecha, idDonante)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El donante " + idDonante + " no está en el ranking del mes " + fecha));
    }
}
