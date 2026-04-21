package ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo;

import lombok.Data;
import org.springframework.stereotype.Component;

@Component
@Data
public class Bien {
    private Long id;
    private String descripcion;
    private String path_foto;
    private Subcategoria subcategoria;

    public Bien(Long id, String descripcion, String path_foto, Subcategoria subcategoria) {
        this.id = id;
        this.descripcion = descripcion;
        this.path_foto = path_foto;
        this.subcategoria = subcategoria;
    }

    public boolean estaDisponible(){

        return subcategoria.estaDisponible();
    }
}
