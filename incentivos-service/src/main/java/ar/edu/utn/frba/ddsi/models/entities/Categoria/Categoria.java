package ar.edu.utn.frba.ddsi.models.entities.Categoria;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import lombok.Data;

import java.util.List;

@Data
public abstract class Categoria {
    private Long id;
    private List<Mision> misiones;
    private EstadoCategoria estado;

    public void agregarMisiones(List<Mision> misiones){
        this.misiones.addAll(misiones);
    }

    public void chequearCategoria(Donante donante) {

        List<EstadoMision> estadoMisiones = misiones.stream().map(mision -> mision.getEstado()).toList();

        if(!misiones.isEmpty() && estadoMisiones.stream().allMatch(estadoMision -> estadoMision == EstadoMision.COMPLETADA)){
            misionesDeCategoriaCompletadas(donante);
        }

    }

    public void misionesDeCategoriaCompletadas(Donante donante){}

    public Mision misionActual(){
        return misiones.stream()
                .filter(mision -> mision.getEstado() != EstadoMision.COMPLETADA)
                .findFirst()
                .orElse(null);

    }

}
