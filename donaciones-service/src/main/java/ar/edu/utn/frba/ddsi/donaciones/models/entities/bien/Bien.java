package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.tipos.TipoBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class Bien {
    private Long id;
    private Subcategoria subcategoria;
    private String descripcion;
    private String path_foto;
    private TipoBienEnum tipoBien;
    private Boolean usado;
    private LocalDate fechaVencimiento;
    public boolean estaDisponible(LocalDate fecha, Boolean nuevo) {
        return (this.fechaVencimiento != null && this.fechaVencimiento.isAfter(fecha)) || (this.usado != null && nuevo != usado);
    }
}