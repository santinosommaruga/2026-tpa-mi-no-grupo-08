package ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienRequest;
import lombok.Data;

@Data
public class Bien {
    private Long id;
    private Long idSubcategoria;
    private String descripcion;
    private String path_foto;
    private TipoBien tipoBien;
    public Bien(Long idSubcategoria, String descripcion, String path_foto, TipoBien tipoBien) {
        this.descripcion = descripcion;
        this.path_foto = path_foto;
        this.idSubcategoria = idSubcategoria;
        this.tipoBien = tipoBien;
    }
    public boolean estaDisponible() {
        return tipoBien.estaDisponible();
    }
}