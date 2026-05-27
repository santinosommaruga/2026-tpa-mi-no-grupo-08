package ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.UpdateBienRequest;
import lombok.Data;

@Data
public class Bien {
    private Long id;
    private String descripcion;
    private String path_foto;
    private Subcategoria subcategoria;
    private TipoBien tipoBien;

    public Bien(String descripcion, String path_foto, Subcategoria subcategoria, TipoBien tipoBien) {
        this.descripcion = descripcion;
        this.path_foto = path_foto;
        this.subcategoria = subcategoria;
        this.tipoBien = tipoBien;
    }

    public boolean estaDisponible() {
        return tipoBien.estaDisponible();
    }

    public void actualizar(UpdateBienRequest request, TipoBien tipoBien, Subcategoria subcategoria) {
        this.descripcion = request.descripcion();
        this.path_foto = request.path_foto();
        this.subcategoria = subcategoria;
        this.tipoBien = tipoBien;
    }
}