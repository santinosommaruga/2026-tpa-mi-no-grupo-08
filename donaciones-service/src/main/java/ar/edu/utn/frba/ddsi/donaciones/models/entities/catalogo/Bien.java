package ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo;

import lombok.Data;

@Data
public class Bien {
    private Long id;
    private String descripcion;
    private String path_foto;
    private Subcategoria subcategoria;
    private TipoBien tipoBien;

    public Bien(Long id, String descripcion, String path_foto, Subcategoria subcategoria, TipoBien tipoBien) {
        this.id = id;
        this.descripcion = descripcion;
        this.path_foto = path_foto;
        this.subcategoria = subcategoria;
        this.tipoBien = tipoBien;
    }

    public boolean estaDisponible() {
        return tipoBien.estaDisponible();
    }
}