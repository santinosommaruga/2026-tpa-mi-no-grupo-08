package ar.edu.utn.frba.ddsi.models.entities.Mision;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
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
        }
        progreso = this.progreso(donante);
    }

    public Integer distanciaAObjetivo(Donante donante){
        return 100 - progreso(donante);
    }

    public void cambiarEstado(EstadoMision estado){
        this.estado = estado;
    }

    public abstract Integer progreso(Donante donante);

}
