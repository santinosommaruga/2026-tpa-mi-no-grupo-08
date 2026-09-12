package ar.edu.utn.frba.ddsi.donaciones.events;

import ar.edu.utn.frba.ddsi.donaciones.dto.notificacion.NotificacionRequest;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class NotificacionPublisher {

  private final RabbitTemplate rabbitTemplate;
  private final String exchange;
  private final String routingKey;

  public NotificacionPublisher(
      RabbitTemplate rabbitTemplate,
      @Value("${notificaciones.rabbit.exchange}") String exchange,
      @Value("${notificaciones.rabbit.routing-key}") String routingKey
  ) {
    this.rabbitTemplate = rabbitTemplate;
    this.exchange = exchange;
    this.routingKey = routingKey;
  }

  public void publicar(NotificacionRequest request) {
    rabbitTemplate.convertAndSend(exchange, routingKey, request);
  }
}