package ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision;

import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Data;

import java.util.List;
import java.util.Objects;

@Data
@Entity
@DiscriminatorValue("COMPLETITUD")
public class Completitud extends Mision {

    @Column(name = "cantidad_categorias_necesarias")
    private Integer cantidadCategoriasNecesarias;

    public void setCantidadCategoriasNecesarias(int cantidadCategoriasNecesarias) {

        if(cantidadCategoriasNecesarias <= 0){
            throw new IllegalArgumentException("La cantidad de categorias necesarias debe ser mayor que 0");
        }

        this.cantidadCategoriasNecesarias = cantidadCategoriasNecesarias;
    }

    @Override
    public Integer progreso(Donante donante){

        List<Donacion> donacionesDonante = donante.getDonaciones();

        if(donacionesDonante == null || donacionesDonante.isEmpty()){
            return 0;
        }

        long cantidadCategorias = donacionesDonante.stream()
                .flatMap(donacion -> donacion.getItemsDonacion().stream())
                .filter(item -> item.getBien() != null && item.getBien().getSubcategoria() != null)
                .map(item -> item.getBien().getSubcategoria().getCategoria())
                .filter(Objects::nonNull)
                .distinct()
                .count();

        return Math.min(((int)(cantidadCategorias * 100) / cantidadCategoriasNecesarias), 100);

    }


}
