package ar.edu.utn.frba.ddsi.models.entities.Ranking;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.YearMonth;

@Data
@NoArgsConstructor
@Entity
@Table(name = "ranking_mensual",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"mes", "posicion"}),
                @UniqueConstraint(columnNames = {"mes", "donante_id"})
        })
public class PosicionRanking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(name = "mes", nullable = false, length = 7)
    private YearMonth mes;

    @Column(name = "posicion", nullable = false)
    private Integer posicion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "donante_id")
    private Donante donante;

    @Column(name = "nombre_usuario")
    private String nombreUsuario;

    @Column(name = "misiones_completadas", nullable = false)
    private Integer misionesCompletadas;

    public PosicionRanking(YearMonth mes, Integer posicion, Donante donante, Integer misionesCompletadas) {
        this.mes = mes;
        this.posicion = posicion;
        this.donante = donante;
        this.nombreUsuario = donante.getNombreUsuario();
        this.misionesCompletadas = misionesCompletadas;
    }

    public Long getIdDonante() {
        return donante.getId();
    }
}
