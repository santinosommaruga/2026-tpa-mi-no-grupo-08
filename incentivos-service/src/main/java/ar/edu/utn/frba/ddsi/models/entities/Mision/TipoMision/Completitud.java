package ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision;

import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Bien.Bien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria.CategoriaBien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.ItemDonacion.ItemDonacion;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import lombok.Data;

import java.util.List;

import static java.lang.Math.min;

@Data
public class Completitud extends Mision {

    private int cantidadCategoriasNecesarias;

    public void setCantidadCategoriasNecesarias(int cantidadCategoriasNecesarias) {

        if(cantidadCategoriasNecesarias <= 0){
            throw new RuntimeException("La cantidad de categorias necesarias debe ser mayor que 0");
        }

        this.cantidadCategoriasNecesarias = cantidadCategoriasNecesarias;
    }

    @Override
    public Integer progreso(Donante donante){

        List<Donacion> donacionesDonante = donante.getDonaciones();

        if(donacionesDonante == null){
            return 0;
        }

        List<ItemDonacion> itemsDonaciones = null;

        for (int i = 0; i < donacionesDonante.size(); i++){
            List<ItemDonacion> items = donacionesDonante.get(i).getItemsDonacion();

            if(itemsDonaciones == null){
                itemsDonaciones = items;
            }
            else{
                itemsDonaciones.addAll(items);
            }
        }

        List<CategoriaBien> categoriasDistintas = itemsDonaciones.stream()
                                                                 .map(item -> item.getBien()
                                                                 .getSubcategoria()
                                                                 .getCategoria())
                                                                 .distinct().toList();

        int cantidadCategorias = categoriasDistintas.size();

        return Math.min(((cantidadCategorias*100)/cantidadCategoriasNecesarias), 100);

    }


}
