package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Unidad;
import lombok.Data;

@Data
public class ItemDonacion {
    private Long id;
    private Bien bien;
    private int cantidad;
    private Unidad unidad;

    public ItemDonacion(Bien bien, int cantidad, Unidad unidad) {
        this.bien = bien;
        this.cantidad = cantidad;
        this.unidad = unidad;
    }

    public void actualizar(Bien bien, int cantidad, Unidad unidad) {
        this.bien = bien;
        this.cantidad = cantidad;
        this.unidad = unidad;
    }
}