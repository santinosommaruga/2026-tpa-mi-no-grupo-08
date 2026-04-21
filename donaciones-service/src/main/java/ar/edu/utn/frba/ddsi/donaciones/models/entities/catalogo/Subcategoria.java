package ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo;

import lombok.Data;

@Data
public class Subcategoria {
    private Long id;
    private String nombre;
    private Categoria categoria;

    public Subcategoria(Long id, String nombre, Categoria categoria) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
    }

    public boolean estaDisponible(){
        return categoria.getTipoCategoria().estaDisponible();
    }
}
