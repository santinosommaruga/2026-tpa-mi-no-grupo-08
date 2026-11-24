package ar.edu.utn.frba.ddsi.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// La cola la consume incentivos, pero se declara también acá: si incentivos nunca arrancó y la cola
// no existe, RabbitMQ descartaría los mensajes. Tiene que quedar igual que en incentivos-service
@Configuration
public class DonacionEntregadaRabbitConfig {

  @Bean
  public DirectExchange incentivosExchange(@Value("${incentivos.rabbit.exchange}") String nombre) {
    return new DirectExchange(nombre, true, false);
  }

  @Bean
  public Queue donacionesEntregadasQueue(@Value("${incentivos.rabbit.queue}") String nombre,
                                         @Value("${incentivos.rabbit.exchange}") String exchange,
                                         @Value("${incentivos.rabbit.dlq-routing-key}") String dlqRoutingKey) {
    return QueueBuilder.durable(nombre)
        .deadLetterExchange(exchange)
        .deadLetterRoutingKey(dlqRoutingKey)
        .build();
  }

  @Bean
  public Binding donacionesEntregadasBinding(Queue donacionesEntregadasQueue, DirectExchange incentivosExchange,
                                             @Value("${incentivos.rabbit.routing-key}") String routingKey) {
    return BindingBuilder.bind(donacionesEntregadasQueue).to(incentivosExchange).with(routingKey);
  }
}
