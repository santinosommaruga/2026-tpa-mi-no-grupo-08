package ar.edu.utn.frba.ddsi.models.entities.Categoria;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class Sostenedor extends Categoria{

    private List<Mision> misiones;

    public Sostenedor(){
        this.misiones = new ArrayList<>();
    }

    @Override
    public void misionesDeCategoriaCompletadas(Donante donante){
        donante.setCategoria(new Transformador());
    }
}
