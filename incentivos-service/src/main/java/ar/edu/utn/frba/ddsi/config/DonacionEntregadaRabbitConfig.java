package ar.edu.utn.frba.ddsi.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import ar.edu.utn.frba.ddsi.events.ReintentoConEsperaRecoverer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Cola de donaciones entregadas que publica logística. Es durable: si incentivos está caído los mensajes esperan acá
@Configuration
public class DonacionEntregadaRabbitConfig {

  @Bean
  public DirectExchange incentivosExchange(@Value("${incentivos.rabbit.exchange}") String nombre) {
    return new DirectExchange(nombre, true, false);
  }

  // Si un mensaje falla después de los reintentos, va a la cola de errores en vez de trabar esta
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

  // Cola de espera: no tiene consumidor. Cada mensaje vive acá el tiempo de espera y cuando se vence
  // RabbitMQ lo devuelve a la cola principal (dead letter con la routing key de siempre)
  @Bean
  public Queue donacionesEntregadasEspera(@Value("${incentivos.rabbit.espera}") String nombre,
                                          @Value("${incentivos.rabbit.exchange}") String exchange,
                                          @Value("${incentivos.rabbit.routing-key}") String routingKey,
                                          @Value("${incentivos.rabbit.espera-ms}") int esperaMs) {
    return QueueBuilder.durable(nombre)
        .ttl(esperaMs)
        .deadLetterExchange(exchange)
        .deadLetterRoutingKey(routingKey)
        .build();
  }

  // Spring Boot lo usa cuando un mensaje agota los reintentos rápidos (spring.rabbitmq.listener.simple.retry)
  @Bean
  public MessageRecoverer reintentoConEsperaRecoverer(RabbitTemplate rabbitTemplate,
                                                      @Value("${incentivos.rabbit.espera}") String colaEspera,
                                                      @Value("${incentivos.rabbit.exchange}") String exchange,
                                                      @Value("${incentivos.rabbit.dlq-routing-key}") String dlqRoutingKey,
                                                      @Value("${incentivos.rabbit.max-reintentos}") int maxReintentos) {
    return new ReintentoConEsperaRecoverer(rabbitTemplate, colaEspera, exchange, dlqRoutingKey, maxReintentos);
  }

  @Bean
  public Queue donacionesEntregadasDlq(@Value("${incentivos.rabbit.dlq}") String nombre) {
    return QueueBuilder.durable(nombre).build();
  }

  @Bean
  public Binding donacionesEntregadasDlqBinding(Queue donacionesEntregadasDlq, DirectExchange incentivosExchange,
                                                @Value("${incentivos.rabbit.dlq-routing-key}") String dlqRoutingKey) {
    return BindingBuilder.bind(donacionesEntregadasDlq).to(incentivosExchange).with(dlqRoutingKey);
  }
}
