package ar.edu.utn.frba.ddsi.notificaciones.models.entities;

import lombok.Getter;
import java.time.LocalDateTime;

@Getter
public class Notificacion {
  private MedioNotificacion tipoNotificacion;
  private String destinatario;
  private String mensaje;
  private boolean completada;
  private LocalDateTime fechaEnviado;

  public Notificacion(MedioNotificacion tipoNotificacion, String destinatario, String mensaje) {
    this.tipoNotificacion = tipoNotificacion;
    this.destinatario = destinatario;
    this.mensaje = mensaje;
    this.completada = false;
  }

  public void marcarComoCompletada() {
    this.completada = true;
    this.fechaEnviado = LocalDateTime.now();
  }
}