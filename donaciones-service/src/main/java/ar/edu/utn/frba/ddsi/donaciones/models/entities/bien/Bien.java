package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.tipos.TipoBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Bien {
    private Long id;
    private Subcategoria subcategoria;
    private String descripcion;
    private String path_foto;
    private TipoBien tipoBien;
    public boolean estaDisponible() {
        return tipoBien.estaDisponible();
    }
}