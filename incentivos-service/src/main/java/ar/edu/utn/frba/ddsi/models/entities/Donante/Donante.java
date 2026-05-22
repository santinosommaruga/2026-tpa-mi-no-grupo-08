package ar.edu.utn.frba.ddsi.models.entities.Donante;

import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;

import java.util.List;


public class Donante {
    private Long id;
    private Categoria categoria;
    private Boolean insigniasVisibles;
    private List<Donacion> donaciones;

    public List<Insignia> agregarInsignia(Insignia insignia){
        return null;
    }

    public void cambiarCategoria(Categoria categoria){

    }

    public void chequearCategoria(){

    }


}
