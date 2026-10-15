package ar.edu.utn.frba.ddsi.models.entities.Mision;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Entity
@Table(name = "mision")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo")
public abstract class Mision {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // EAGER: los controllers mapean la insignia a DTO fuera de la transacción

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "insignia_id")
    private Insignia insignia;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoMision estado;

    @Column(name = "progreso")
    private Integer progreso;

    @Column(name = "fecha_iniciada")
    private LocalDateTime fechaIniciada;

    @Column(name = "fecha_completada")
    private LocalDateTime fechaCompletada;

    public void iniciar() {
        if (this.estado == null || this.estado == EstadoMision.SIN_EMPEZAR) {
            this.estado = EstadoMision.EN_CURSO;
            this.fechaIniciada = LocalDateTime.now();
        }
    }

    public void chequearProgreso(Donante donante){
        if (this.estado == EstadoMision.COMPLETADA) {
            return;
        }
        this.progreso = this.progreso(donante);
        if (this.progreso >= 100){
            this.cambiarEstado(EstadoMision.COMPLETADA);
            this.fechaCompletada = LocalDateTime.now();
        }
    }

    public Integer distanciaAObjetivo(Donante donante){
        return 100 - progreso(donante);
    }

    public void cambiarEstado(EstadoMision estado){
        this.estado = estado;
    }

    public abstract Integer progreso(Donante donante);

}