package ar.edu.utn.frba.ddsi.models.entities.Donacion.ItemDonacion;

import ar.edu.utn.frba.ddsi.models.entities.Donacion.Bien.Bien;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "item_donacion")
public class ItemDonacion {
    @Id
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.MERGE)
    @JoinColumn(name = "bien_id")
    private Bien bien;

    @Column(name = "cantidad")
    private Long cantidad;

    @Enumerated(EnumType.STRING)
    @Column(name = "unidad")
    private Unidad unidad;
}