package ar.edu.utn.frba.ddsi.models.entities.Mision;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import lombok.Data;

<<<<<<< HEAD
import java.time.LocalDateTime;
=======
import java.time.LocalDate;
>>>>>>> 90e5f534ca9c81d24670ecc0ef641f0dda0567b9

@Data
public abstract class Mision {
    private Long id;
    private Insignia insignia;
    private EstadoMision estado;
<<<<<<< HEAD
    private Integer progreso;
    private LocalDateTime fechaIniciada;
    private LocalDateTime fechaCompletada;

=======
    private LocalDate fecha;
>>>>>>> 90e5f534ca9c81d24670ecc0ef641f0dda0567b9

    public void chequearProgreso(Donante donante){
        if (this.progreso(donante) == 100){
            this.cambiarEstado(EstadoMision.COMPLETADA);
            this.fecha = LocalDate.now();
            //TODO: Hacer algo con la insignia, o sea llamar a la funcion para que active el flujo de publicacion y demas
        }
        progreso = this.progreso(donante);
    }

    public Integer progreso(Donante donante){return null;}

    public Integer distanciaAObjetivo(Donante donante){
        return 100 - progreso(donante);
    }

    public void cambiarEstado(EstadoMision estado){
        this.estado = estado;
    }

}
