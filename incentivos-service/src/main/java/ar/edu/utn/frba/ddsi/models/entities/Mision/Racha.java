package ar.edu.utn.frba.ddsi.models.entities.Mision;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;

public class Racha extends Mision {
    private Insignia insignia;
    private Boolean completada;

    @Override
    public void chequearProgreso(Donante donante){
        //TODO
    }

    @Override
    public Integer progreso(Donante donante){
        //TODO
        return null;}

    @Override
    public Integer distanciaAObjetivo(Donante donante){
        //TODO
        return null;}
}
