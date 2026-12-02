package ar.edu.utn.frba.ddsi.events;

import ar.edu.utn.frba.ddsi.DTOs.DonacionEntregadaEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DonacionEntregadaPublisher {

  private final RabbitTemplate rabbitTemplate;
  private final String exchange;
  private final String routingKey;

  public DonacionEntregadaPublisher(
      RabbitTemplate rabbitTemplate,
      @Value("${incentivos.rabbit.exchange}") String exchange,
      @Value("${incentivos.rabbit.routing-key}") String routingKey
  ) {
    this.rabbitTemplate = rabbitTemplate;
    this.exchange = exchange;
    this.routingKey = routingKey;
  }

  public void publicar(DonacionEntregadaEvent evento) {
    rabbitTemplate.convertAndSend(exchange, routingKey, evento);
  }
}
