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

    @OneToMany
    @JoinColumn(name = "donacion_id", referencedColumnName = "id")
    private List<ItemDonacion> itemsDonacion;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoDonacion estado;

}
