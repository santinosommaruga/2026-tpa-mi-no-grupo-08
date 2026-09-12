package ar.edu.utn.frba.ddsi.notificaciones.events;

import ar.edu.utn.frba.ddsi.notificaciones.dto.notificacion.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificacionListener {

  private final NotificacionService notificacionService;

  public NotificacionListener(NotificacionService notificacionService) {
    this.notificacionService = notificacionService;
  }

  @RabbitListener(queues = "${notificaciones.rabbit.queue}")
  public void onNotificacion(NotificacionRequest request) {
    notificacionService.enviar(request);
  }
}