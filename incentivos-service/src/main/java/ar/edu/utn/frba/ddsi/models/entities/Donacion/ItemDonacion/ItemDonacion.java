package ar.edu.utn.frba.ddsi.models.entities.Donacion.ItemDonacion;

import ar.edu.utn.frba.ddsi.models.entities.Donacion.Bien.Bien;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "item_donacion")
public class ItemDonacion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", referencedColumnName = "id")
    private Bien bien;

    @Column(name = "cantidad")
    private Long cantidad;

    private Unidad unidad;
    //TODO: habria que persistirla?
}
