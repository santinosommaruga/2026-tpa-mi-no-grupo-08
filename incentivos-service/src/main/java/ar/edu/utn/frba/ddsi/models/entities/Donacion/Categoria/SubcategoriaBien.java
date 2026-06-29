package ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria;

import lombok.Data;

import java.util.UUID;

@Data
public class SubcategoriaBien {
    private Long id;
    private String nombre;
    private CategoriaBien categoria;
}
