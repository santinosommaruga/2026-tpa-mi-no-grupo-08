package ar.edu.utn.frba.ddsi.notificaciones.models.entities;

import lombok.Getter;

@Getter
public class Notificacion {
  private String destinatario;
  private String mensaje;
  private boolean completada;

  public Notificacion(String destinatario, String mensaje) {
    this.destinatario = destinatario;
    this.mensaje = mensaje;
    this.completada = false;
  }

  public void marcarComoCompletada() {
    this.completada = true;
  }
}
