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

    public Categoria chequearCategoria(Donante donante) {
            if(this.misionesDeCategoriaCompletadas()){
                this.estado = EstadoCategoria.COMPLETADA;
                return donante.getCategorias().stream()
                        .filter(categoria -> categoria.getEstado() == EstadoCategoria.BLOQUEADA)
                        .findFirst()
                        .map(siguiente -> {
                            siguiente.esLaActual();
                            return siguiente;
                        })
                        .orElse(this);
            }
        return this;
    }

    public boolean misionesDeCategoriaCompletadas(){
        return !misiones.isEmpty()
                && misiones.stream().allMatch(mision -> mision.getEstado() == EstadoMision.COMPLETADA);
    }

    public Mision misionActual(){
        return misiones.stream()
                       .filter(mision -> mision.getEstado() != EstadoMision.COMPLETADA)
                       .findFirst()
                       .orElse(null);

    }

    public void esLaActual(){
        this.estado = EstadoCategoria.ACTUAL;
    }

}
