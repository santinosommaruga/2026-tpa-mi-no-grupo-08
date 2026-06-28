package ar.edu.utn.frba.ddsi.models.entities.Categoria;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class Categoria {
    public Long id;
    public List<Mision> misiones;
    public EstadoCategoria estado;
    public TipoCategoria tipoCategoria;
    public LocalDateTime fechaInicio;
    public LocalDateTime fechaCompletada;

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
