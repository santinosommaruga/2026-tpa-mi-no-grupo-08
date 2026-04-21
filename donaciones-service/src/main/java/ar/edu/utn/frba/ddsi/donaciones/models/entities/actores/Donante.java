package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores;

import lombok.Data;

@Data
public class Donante {
    private Persona tipoPersona;

    public Donante(Persona tipoPersona){
        this.tipoPersona = tipoPersona;
    }

}
