package ar.edu.utn.frba.ddsi.models.entities.Mision;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Data
@AllArgsConstructor
public abstract class Mision {
    private Long id;
    private Insignia insignia;
    private EstadoMision estado;
    private Integer progreso;
    private LocalDateTime fechaIniciada;
    private LocalDateTime fechaCompletada;

    public void chequearProgreso(Donante donante){
        if (this.progreso(donante) == 100){
            this.cambiarEstado(EstadoMision.COMPLETADA);
            this.fechaCompletada = LocalDateTime.now();
            //TODO: Hacer algo con la insignia, o sea llamar a la funcion para que active el flujo de publicacion y demas
        }
        progreso = this.progreso(donante);
    }

    public Integer distanciaAObjetivo(Donante donante){
        return 100 - progreso(donante);
    }

    public void cambiarEstado(EstadoMision estado){
        this.estado = estado;
    }

    public Integer progreso(Donante donante){return null;}

}
