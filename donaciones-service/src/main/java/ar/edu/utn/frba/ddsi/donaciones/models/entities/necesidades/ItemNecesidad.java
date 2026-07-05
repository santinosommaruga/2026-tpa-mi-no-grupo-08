package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Unidad;
import lombok.Data;

@Data
public class ItemNecesidad {
    private Long id;
    private Long idBien;
    private Long idSolicitud;
    private int cantidad;
    private Unidad unidad;

    public ItemNecesidad(Long idBien, Long idSolicitud, int cantidad, Unidad unidad) {
        this.idBien = idBien;
        this.idSolicitud = idSolicitud;
        this.cantidad = cantidad;
        this.unidad = unidad;
    }
}