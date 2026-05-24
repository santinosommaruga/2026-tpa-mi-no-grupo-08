package ar.edu.utn.frba.ddsi.models.entities.Categoria;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;

import java.util.List;

public class Transformador extends Categoria{

    private List<Mision> misiones;

    @Override
    public void chequearCategoria(Donante donante) {
        //TODO
    }
}
