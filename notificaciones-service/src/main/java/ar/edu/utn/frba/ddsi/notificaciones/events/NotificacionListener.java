package ar.edu.utn.frba.ddsi.notificaciones.events;

import ar.edu.utn.frba.ddsi.notificaciones.dto.notificacion.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class NotificacionListener {

  private final NotificacionService notificacionService;

  public NotificacionListener(NotificacionService notificacionService) {
    this.notificacionService = notificacionService;
  }

  @RabbitListener(queues = "${notificaciones.rabbit.queue}")
  public void onNotificacion(
      NotificacionRequest request,
      Channel channel,
      @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag
  ) throws Exception {
    try {
      notificacionService.enviar(request);
      channel.basicAck(deliveryTag, false);   // éxito: eliminá el mensaje de la queue
    } catch (Exception e) {
      channel.basicNack(deliveryTag, false, false);  // falla: mandá a la DLQ
      System.err.println("Error procesando notificación, mensaje enviado a DLQ: " + e.getMessage());
    }
  }
}