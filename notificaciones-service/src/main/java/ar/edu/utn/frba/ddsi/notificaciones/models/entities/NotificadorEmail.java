package ar.edu.utn.frba.ddsi.notificaciones.models.entities;

public class NotificadorEmail implements Notificador {
  @Override
  public void enviar(Notificacion notificacion) {
    System.out.println("Enviando email a " + notificacion.getDestinatario()
        + ": " + notificacion.getMensaje());
    notificacion.marcarComoCompletada();
  }
}
