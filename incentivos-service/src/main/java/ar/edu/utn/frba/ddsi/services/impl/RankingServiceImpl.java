package ar.edu.utn.frba.ddsi.services.impl;

import ar.edu.utn.frba.ddsi.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.models.entities.Ranking.PosicionRanking;
import ar.edu.utn.frba.ddsi.models.entities.Ranking.Ranking;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.repositories.RankingRepository;
import ar.edu.utn.frba.ddsi.services.RankingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

@Service
public class RankingServiceImpl implements RankingService {
    private static final Logger LOGGER = LoggerFactory.getLogger(RankingServiceImpl.class);

    private final DonanteRepository donanteRepository;
    private final RankingRepository rankingRepository;
    private final ZoneId zona;
    private final boolean mesEnCurso;

    public RankingServiceImpl(DonanteRepository donanteRepository, RankingRepository rankingRepository,
                              @Value("${incentivos.ranking.zona}") String zona,
                              @Value("${incentivos.ranking.mes-en-curso:false}") boolean mesEnCurso) {
        this.donanteRepository = donanteRepository;
        this.rankingRepository = rankingRepository;
        this.zona = ZoneId.of(zona);
        this.mesEnCurso = mesEnCurso;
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
    @Transactional
    public Ranking calcularRankingDelMesAnterior() {
        return calcularRankingMensual(YearMonth.now(zona).minusMonths(1));
    }

    // En producción corre el día 1 y calcula el mes que cerró. Para la demo se configura cada 1 o 2 minutos
    // con incentivos.ranking.mes-en-curso=true, así se ven las misiones que se van completando en el momento
    @Scheduled(cron = "${incentivos.ranking.cron}", zone = "${incentivos.ranking.zona}")
    @Transactional
    public Ranking calcularRankingProgramado() {
        YearMonth mes = mesEnCurso ? YearMonth.now(zona) : YearMonth.now(zona).minusMonths(1);
        LOGGER.info("Calculando el ranking programado de {}", mes);
        return calcularRankingMensual(mes);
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
