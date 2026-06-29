package ar.edu.utn.frba.ddsi.models.entities.Donacion.ItemDonacion;

import ar.edu.utn.frba.ddsi.models.entities.Donacion.Bien.Bien;
import lombok.Data;

import java.util.UUID;

@Data
public class ItemDonacion {
    private Long id;
    private Bien bien;
    private Long cantidad;
    private Unidad unidad;
}
