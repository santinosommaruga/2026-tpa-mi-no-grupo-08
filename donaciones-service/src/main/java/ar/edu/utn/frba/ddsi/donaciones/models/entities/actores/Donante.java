package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Persona;
import lombok.Data;
import lombok.Getter;

import java.util.Set;

@Data
public class Donante {
    @Getter
    private Persona tipoPersona;

    public Donante(Persona tipoPersona){
        this.tipoPersona = tipoPersona;
    }

    // Metodos que faltarian para que funcione Repositorio Donante
//    public Long getIdentificador() {
//        //TODO
//        return null;
//    }
//    public Set<Contacto> getContactos() {
//        //TODO
//        return null;
//    }
//    public String getNombre () {
//        //TODO
//        return null;
//    }
//    public String setNombre (String nombre) {
//        //TODO
//        return null;
//    }
}
