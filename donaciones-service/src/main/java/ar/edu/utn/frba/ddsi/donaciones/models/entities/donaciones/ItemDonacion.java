package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Unidad;
import lombok.Data;

@Data
public class ItemDonacion {
    private Long id;
    private Bien bien;
    private Donacion donacion;
    private int cantidad;
    private Unidad unidad;

    public ItemDonacion(Long id, Bien bien, Donacion donacion, int cantidad, Unidad unidad) {
        this.id = id;
        this.bien = bien;
        this.donacion = donacion;
        this.cantidad = cantidad;
        this.unidad = unidad;
    }

}
