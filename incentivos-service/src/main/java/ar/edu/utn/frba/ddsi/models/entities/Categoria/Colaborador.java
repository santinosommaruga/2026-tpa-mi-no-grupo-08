package ar.edu.utn.frba.ddsi.models.entities.Categoria;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class Colaborador extends Categoria{
   public Colaborador(EstadoCategoria estado){
        this.misiones = new ArrayList<>();
        this.estado = estado;
    }

    @Override
    public void misionesDeCategoriaCompletadas(Donante donante){
        this.estado = EstadoCategoria.COMPLETADA;
        donante.agregarCategoria(new Sostenedor(EstadoCategoria.ACTUAL));
    }
}
