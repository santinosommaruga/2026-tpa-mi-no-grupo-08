package ar.edu.utn.frba.ddsi.repositories.mysql;

import ar.edu.utn.frba.ddsi.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.models.entities.Ranking.PosicionRanking;
import ar.edu.utn.frba.ddsi.models.entities.Ranking.Ranking;
import ar.edu.utn.frba.ddsi.repositories.RankingRepository;
import ar.edu.utn.frba.ddsi.repositories.spring.PosicionRankingRepositorySpringData;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Repository
@AllArgsConstructor
public class RankingRepositoryImplJPA implements RankingRepository {

    private final PosicionRankingRepositorySpringData springDataRepository;

    // Si el ranking del mes ya existía, se reemplaza por el recalculado
    @Override
    @Transactional
    public void save(Ranking ranking) {
        springDataRepository.borrarPorMes(ranking.getMes());
        springDataRepository.saveAll(ranking.getPosiciones());
    }

    @Override
    public Ranking obtenerRankingMes(YearMonth fecha) {
        List<PosicionRanking> posiciones = springDataRepository.findByMesOrderByPosicion(fecha);
        if (posiciones.isEmpty()) {
            throw new ResourceNotFoundException("No hay ranking para el mes " + fecha);
        }
        return new Ranking(fecha, posiciones);
    }

    @Override
    public List<YearMonth> mesesConRanking() {
        return springDataRepository.mesesConRanking();
    }

    @Override
    public Optional<PosicionRanking> posicionDelDonante(YearMonth fecha, Long idDonante) {
        return springDataRepository.findByMesAndDonanteId(fecha, idDonante);
    }
}
