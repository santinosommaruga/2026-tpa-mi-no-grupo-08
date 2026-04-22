package ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class Categoria {
    private Long id;
    private String nombre;
    private TipoCategoria tipoCategoria;
    List<Subcategoria> subcategorias;

    public Categoria(Long id, String nombre, TipoCategoria tipoCategoria) {
        this.id = id;
        this.nombre = nombre;
        this.tipoCategoria = tipoCategoria;
        this.subcategorias = new ArrayList<>();
    }
    public void agregarSubcategoria(Subcategoria subcategoria) {
        this.subcategorias.add(subcategoria);
    }
    public boolean estaDisponible() {
        return this.tipoCategoria.estaDisponible();
    }
}
