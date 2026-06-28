package ar.edu.utn.frba.ddsi.models.entities.Ranking;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import lombok.Data;

import java.time.YearMonth;
import java.util.List;

@Data
public class Ranking {
    private List<Donante> donantes;
    private YearMonth fechaRanking;

    public Ranking(List<Donante> donantes, YearMonth fechaRanking){
        this.donantes = donantes;
        this.fechaRanking = fechaRanking;
    }
}
