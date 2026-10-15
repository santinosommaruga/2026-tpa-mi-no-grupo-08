package ar.edu.utn.frba.ddsi.models.entities.Ranking;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import lombok.Getter;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Getter
public class Ranking {
    private final YearMonth mes;
    private final List<PosicionRanking> posiciones;

    public Ranking(YearMonth mes, List<PosicionRanking> posiciones) {
        this.mes = mes;
        this.posiciones = posiciones;
    }

    public static Ranking calcular(YearMonth mes, List<Donante> donantes) {
        List<MisionesDelMes> activos = donantes.stream()
                .map(donante -> new MisionesDelMes(donante, donante.cantidadMisionesCompletadasEnElMes(mes)))
                .filter(conteo -> conteo.cantidad() > 0)
                .sorted(Comparator.comparingInt(MisionesDelMes::cantidad).reversed()
                        .thenComparing(conteo -> conteo.donante().getId()))
                .toList();
        List<PosicionRanking> posiciones = new ArrayList<>();
        for (MisionesDelMes conteo : activos) {
            posiciones.add(new PosicionRanking(mes, posiciones.size() + 1, conteo.donante(), conteo.cantidad()));
        }
        return new Ranking(mes, posiciones);
    }

    public Ranking primeros(int cantidad) {
        return new Ranking(mes, posiciones.stream().limit(cantidad).toList());
    }

    private record MisionesDelMes(Donante donante, int cantidad) {
    }
}
