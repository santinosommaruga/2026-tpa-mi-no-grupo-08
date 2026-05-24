package ar.edu.utn.frba.ddsi.models.entities.Mision;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;

public abstract class Mision {
    private Insignia insignia;
    private EstadoMision estado;

    public void chequearProgreso(Donante donante){}
    public Integer progreso(Donante donante){return null;}
    public Integer distanciaAObjetivo(Donante donante){return null;}

}
