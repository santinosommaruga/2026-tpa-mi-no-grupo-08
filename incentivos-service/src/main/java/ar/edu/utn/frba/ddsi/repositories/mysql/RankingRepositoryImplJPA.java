package ar.edu.utn.frba.ddsi.repositories.mysql;

import ar.edu.utn.frba.ddsi.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Ranking.PosicionRanking;
import ar.edu.utn.frba.ddsi.models.entities.Ranking.Ranking;
import ar.edu.utn.frba.ddsi.repositories.RankingRepository;
import ar.edu.utn.frba.ddsi.repositories.spring.PosicionRankingRepositorySpringData;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Repository
@AllArgsConstructor
public class RankingRepositoryImplJPA implements RankingRepository {

    private final PosicionRankingRepositorySpringData springDataRepository;

    // Si el ranking del mes ya existía, se reemplaza por el recalculado
    @Override
    @Transactional
    public void save(Ranking ranking) {
        YearMonth fecha = ranking.getFechaRanking();
        String mes = fecha.toString();
        springDataRepository.borrarPorMes(mes);

        List<PosicionRanking> posiciones = new ArrayList<>();
        List<Donante> donantes = ranking.getDonantes();
        for (int i = 0; i < donantes.size(); i++) {
            Donante donante = donantes.get(i);
            posiciones.add(new PosicionRanking(mes, i + 1, donante, donante.cantidadMisionesCompletadasEnElMes(fecha)));
        }
        springDataRepository.saveAll(posiciones);
    }

    @Override
    public Ranking obtenerRankingMes(YearMonth fecha) {
        List<PosicionRanking> posiciones = springDataRepository.findByMesOrdenado(fecha.toString());
        if (posiciones.isEmpty()) {
            throw new ResourceNotFoundException("No hay ranking calculado para el mes " + fecha);
        }
        List<Donante> donantes = posiciones.stream().map(PosicionRanking::getDonante).toList();
        return new Ranking(donantes, fecha);
    }
}
