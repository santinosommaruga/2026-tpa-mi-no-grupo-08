package ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo;

import lombok.Data;

@Data
public class Categoria {
    private Long id;
    private String nombre;
    private TipoCategoria tipoCategoria;

    public Categoria(Long id, String nombre, TipoCategoria tipoCategoria) {
        this.id = id;
        this.nombre = nombre;
        this.tipoCategoria = tipoCategoria;
    }
}
