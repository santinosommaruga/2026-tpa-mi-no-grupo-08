package ar.edu.utn.frba.ddsi.notificaciones.models.entities;

import jakarta.persistence.*;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Entity
@Table(name = "evento_notificacion")
public class EventoNotificacion {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private EstadoNotificacion estado;

  @Column(nullable = false)
  private LocalDateTime fechaHora;

  @Column(columnDefinition = "TEXT")
  private String detalle;

  @ManyToOne
  @JoinColumn(name = "notificacion_id", nullable = false)
  private Notificacion notificacion;

  public EventoNotificacion() {}

  public EventoNotificacion(EstadoNotificacion estado, String detalle, Notificacion notificacion) {
    this.estado = estado;
    this.detalle = detalle;
    this.notificacion = notificacion;
    this.fechaHora = LocalDateTime.now();
  }
}
