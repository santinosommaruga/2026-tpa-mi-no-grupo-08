package ar.edu.utn.frba.ddsi.notificaciones.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class NotificacionRabbitConfig {

  @Value("${notificaciones.rabbit.exchange}")
  private String exchangeName;

  @Value("${notificaciones.rabbit.routing-key}")
  private String routingKey;

  @Value("${notificaciones.rabbit.queue}")
  private String queueName;

  @Bean
  public DirectExchange notificacionesExchange() {
    return new DirectExchange(exchangeName, true, false);
  }

  @Bean
  public Queue notificacionesQueue() {
    return QueueBuilder.durable(queueName).build();
  }

  @Bean
  public Binding notificacionesBinding(Queue notificacionesQueue, DirectExchange notificacionesExchange) {
    return BindingBuilder.bind(notificacionesQueue).to(notificacionesExchange).with(routingKey);
  }

  @Bean
  public MessageConverter jsonMessageConverter() {
    return new JacksonJsonMessageConverter();
  }
}