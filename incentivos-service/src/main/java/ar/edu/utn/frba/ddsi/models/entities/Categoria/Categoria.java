package ar.edu.utn.frba.ddsi.models.entities.Categoria;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;

import java.util.List;

public abstract class Categoria {
    private List<Mision> misiones;

    public void chequearCategoria(Donante donante) {

        List<EstadoMision> estadoMisiones = misiones.stream().map(mision -> mision.getEstado()).toList();

        if(estadoMisiones.stream().allMatch(estadoMision -> estadoMision == EstadoMision.COMPLETADA)){
            misionesDeCategoriaCompletadas();
        }

    }

    public void misionesDeCategoriaCompletadas(){}

}
