package ar.edu.utn.frba.ddsi.notificaciones.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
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

  private String dlqName() { return queueName + ".dlq"; }

  @Bean
  public DirectExchange notificacionesExchange() {
    return new DirectExchange(exchangeName, true, false);
  }

  @Bean
  public Queue notificacionesQueue() {
    return QueueBuilder.durable(queueName)
        .withArgument("x-dead-letter-exchange", "")
        .withArgument("x-dead-letter-routing-key", dlqName())
        .build();
  }

  @Bean
  public Queue notificacionesDlq() {
    return QueueBuilder.durable(dlqName()).build();
  }

  @Bean
  public Binding notificacionesBinding(Queue notificacionesQueue, DirectExchange notificacionesExchange) {
    return BindingBuilder.bind(notificacionesQueue).to(notificacionesExchange).with(routingKey);
  }

  @Bean
  public MessageConverter jsonMessageConverter() {
    return new JacksonJsonMessageConverter();
  }

  @Bean
  public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
      ConnectionFactory connectionFactory,
      MessageConverter jsonMessageConverter
  ) {
    SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
    factory.setConnectionFactory(connectionFactory);
    factory.setMessageConverter(jsonMessageConverter);
    factory.setAcknowledgeMode(AcknowledgeMode.MANUAL);
    return factory;
  }
}