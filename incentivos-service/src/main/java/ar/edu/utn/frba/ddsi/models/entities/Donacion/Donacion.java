package ar.edu.utn.frba.ddsi.models.entities.Donacion;

import ar.edu.utn.frba.ddsi.models.entities.Donacion.ItemDonacion.ItemDonacion;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Entity
@Table(name = "donacion")
public class Donacion {
    @Id
    private Long id;

    @Column(name = "fecha")
    private LocalDate fecha;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "donacion_id")
    private List<ItemDonacion> itemsDonacion;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado")
    private EstadoDonacion estado;
}