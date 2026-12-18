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
@Table(name = "item_donacion")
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

    private Double peso;

    @Embedded
    private Dimensiones dimensiones;

    public ItemDonacion(Long id, Bien bien, Double cantidad, Boolean usado, LocalDate fechaVencimiento, String path_foto) {
        this(id, bien, cantidad, usado, fechaVencimiento, path_foto, null, null);
    }

    public Boolean esCompatibleCon(ItemDonacion otro){
        if (otro == null || otro.getBien() == null || this.bien == null) {
            return false;
        }

        TipoBienEnum tipoEste = this.bien.getTipoBien();
        TipoBienEnum tipoOtro = otro.getBien().getTipoBien();

        if (tipoEste != tipoOtro) {
            return false;
        }

        return switch (tipoEste) {
            case PERECEDERO -> Objects.equals(this.fechaVencimiento, otro.getFechaVencimiento());
            case ESTADO_USO -> Objects.equals(this.usado, otro.getUsado());
            case NORMAL -> true;
        };
    }
}

