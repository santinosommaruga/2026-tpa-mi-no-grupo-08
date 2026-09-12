package ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria;

import lombok.Data;

@Data
public class SubcategoriaBien {
    private Long id;
    private String nombre;
    private CategoriaBien categoria;
}
