package ar.edu.utn.frba.ddsi.models.entities.Donacion;

import ar.edu.utn.frba.ddsi.models.entities.Donacion.ItemDonacion.ItemDonacion;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Entity
@Table(name = "donacion")
public class Donacion {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private Long uuid;
    @Column(name = "fecha")
    private LocalDate fecha;
    @Column(name = "item_donacion")
    private List<ItemDonacion> itemsDonacion;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoDonacion estado;

}
