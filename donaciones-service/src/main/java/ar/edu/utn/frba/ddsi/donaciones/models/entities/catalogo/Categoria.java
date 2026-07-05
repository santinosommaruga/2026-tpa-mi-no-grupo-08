package ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class Categoria {
    private Long id;
    private String nombre;
    public Categoria(String nombre) {
        this.nombre = nombre;
    }
}
