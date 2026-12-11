package ar.edu.utn.frba.ddsi.notificaciones.models.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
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

  // Sin esto, al pasar a JSON la notificación incluye sus eventos y cada evento vuelve a incluir la notificación (ciclo infinito)
  @JsonIgnore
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