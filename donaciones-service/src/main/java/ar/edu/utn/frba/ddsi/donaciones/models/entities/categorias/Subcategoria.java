package ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Subcategoria {
    private Long id;
    private String nombre;
    private Categoria categoria;
    private Unidad unidad;
}