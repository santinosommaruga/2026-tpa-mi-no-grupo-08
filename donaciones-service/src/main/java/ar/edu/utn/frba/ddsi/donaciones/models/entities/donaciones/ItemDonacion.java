package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;

import static ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.TipoBienEnum.*;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.TipoBienEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "ItemDonacion")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemDonacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "Bien_ID", nullable = false)
    private Bien bien;

    private Double cantidad;

    private Boolean usado;

    private LocalDate fechaVencimiento;

    private String path_foto;

    public Boolean esCompatibleCon(ItemDonacion otro){
        if (otro == null || otro.getBien() == null || this.bien == null) {
            return false;
        }

        TipoBienEnum tipoEste = this.bien.getTipoBien();
        TipoBienEnum tipoOtro = otro.getBien().getTipoBien();

        // Si no son del mismo tipo, nunca son compatibles
        if (tipoEste != tipoOtro) {
            return false;
        }

        // 2. Evaluar condiciones según el tipo de bien
        return switch (tipoEste) {
            case PERECEDERO -> Objects.equals(this.fechaVencimiento, otro.getFechaVencimiento());
            case ESTADO_USO -> Objects.equals(this.usado, otro.getUsado());
            case NORMAL -> true;
        };
    }
}

