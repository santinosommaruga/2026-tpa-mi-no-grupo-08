package ar.edu.utn.frba.ddsi.models.entities.Donante;

import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.EstadoCategoria;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import lombok.*;

import java.util.List;

@Data
public class Donante {
    private Long id;
    private List<Categoria> categorias;
    private Boolean insigniasVisibles;
    private List<Donacion> donaciones;

    public void agregarCategoria(Categoria categoria){
        categorias.add(categoria);
    }

    public Categoria categoriaActual(){
        return categorias.stream().filter(categoria -> categoria.getEstado() == EstadoCategoria.ACTUAL).toList().getFirst();
    }


}
