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

  @Column(length = 1000)
  private String mensaje;

  @Column
  private boolean completada;

  @Column
  private LocalDateTime fechaEnviado;

  public Notificacion(MedioNotificacion tipoNotificacion, String destinatario, String mensaje) {
    this.tipoNotificacion = tipoNotificacion;
    this.destinatario = destinatario;
    this.mensaje = mensaje;
    this.completada = false;
  }

  public Notificacion() {}

  public void marcarComoCompletada() {
    this.completada = true;
    this.fechaEnviado = LocalDateTime.now();
  }
}