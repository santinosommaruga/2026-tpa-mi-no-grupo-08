package ar.edu.utn.frba.ddsi.models.entities.Ranking;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.YearMonth;
import java.util.List;

@Data
@NoArgsConstructor
@Entity
@Table(name = "ranking")
public class Ranking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToMany
    @JoinTable(
            name = "ranking_donante",
            joinColumns = @JoinColumn(name = "ranking_id"),
            inverseJoinColumns = @JoinColumn(name = "donante_id")
    )
    @OrderColumn(name = "posicion")
    private List<Donante> donantes;

    @Column(name = "fecha_ranking", length = 7)
    private YearMonth fechaRanking;

    public Ranking(List<Donante> donantes, YearMonth fechaRanking){
        this.donantes = donantes;
        this.fechaRanking = fechaRanking;
    }
}