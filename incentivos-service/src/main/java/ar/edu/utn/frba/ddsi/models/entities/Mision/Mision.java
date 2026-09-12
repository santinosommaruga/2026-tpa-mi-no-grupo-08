package ar.edu.utn.frba.ddsi.models.entities.Mision;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@MappedSuperclass
public abstract class Mision {
    @Id @GeneratedValue
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mision_id", referencedColumnName = "id")
    private Insignia insignia;

    @Enumerated(value = EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoMision estado;

    @Column(name = "progreso")
    private Integer progreso;

    @Column(name = "fecha_iniciada")
    private LocalDateTime fechaIniciada;

    @Column(name = "fecha_completada")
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
