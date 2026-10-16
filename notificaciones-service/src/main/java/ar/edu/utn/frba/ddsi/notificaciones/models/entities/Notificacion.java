package ar.edu.utn.frba.ddsi.notificaciones.models.entities;

import jakarta.persistence.*;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Entity
@Table(name = "notificacion")
public class Notificacion extends Persistente {

  @Column
  @Enumerated(EnumType.STRING)
  private MedioNotificacion tipoNotificacion;

  @Column
  private String destinatario;

  @Column(columnDefinition = "TEXT")
  private String mensaje;

  @Column
  @Enumerated(EnumType.STRING)
  private EstadoNotificacion estado;

  @Column
  private LocalDateTime fechaEnviado;

  public Notificacion(MedioNotificacion tipoNotificacion, String destinatario, String mensaje) {
    this.tipoNotificacion = tipoNotificacion;
    this.destinatario = destinatario;
    this.mensaje = mensaje;
    this.estado = EstadoNotificacion.PENDIENTE;
  }

  public Notificacion() {}

  public void marcarComoEnviada() {
    this.estado = EstadoNotificacion.ENVIADA;
    this.fechaEnviado = LocalDateTime.now();
  }

  public void marcarComoFallida() {
    this.estado = EstadoNotificacion.FALLIDA;
  }
}