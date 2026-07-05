package ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;
import org.springframework.stereotype.Component;

@Component
public class SMSSimuladoAdapter implements NotificacionAdapter {

  @Override
  public void enviar(Notificacion notificacion) {
    System.out.println("SMS simulado a " + notificacion.getDestinatario() + ": " + notificacion.getMensaje());
    notificacion.marcarComoCompletada();
  }
}