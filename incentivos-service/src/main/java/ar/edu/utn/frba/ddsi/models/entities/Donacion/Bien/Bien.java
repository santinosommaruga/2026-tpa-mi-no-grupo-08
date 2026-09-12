package ar.edu.utn.frba.ddsi.models.entities.Donacion.Bien;

import ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria.SubcategoriaBien;
import lombok.Data;

@Data
public class Bien {
    private Long id;
    private SubcategoriaBien subcategoria;
}
