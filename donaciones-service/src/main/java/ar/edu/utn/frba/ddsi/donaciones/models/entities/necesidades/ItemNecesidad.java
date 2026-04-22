package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Unidad;
import lombok.Data;

@Data
public class ItemNecesidad {
    private Bien bien;
    private int cantidad;
    private Unidad unidad;
    private SolicitudNecesidad solicitudNecesidad;

    public ItemNecesidad(Bien bien, int cantidad, Unidad unidad) {
        this.bien = bien;
        this.cantidad = cantidad;
        this.unidad = unidad;
    }
}
