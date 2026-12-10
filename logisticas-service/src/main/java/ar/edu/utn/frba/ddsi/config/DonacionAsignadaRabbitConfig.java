package ar.edu.utn.frba.ddsi.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DonacionAsignadaRabbitConfig {

    @Bean
    public DirectExchange logisticaExchange(@Value("${logistica.rabbit.exchange}") String nombre) {
        return new DirectExchange(nombre, true, false);
    }

    @Bean
    public Queue donacionesAsignadasQueue(@Value("${logistica.rabbit.queue}") String nombre,
                                          @Value("${logistica.rabbit.exchange}") String exchange,
                                          @Value("${logistica.rabbit.dlq-routing-key}") String dlqRoutingKey) {
        return QueueBuilder.durable(nombre)
                .deadLetterExchange(exchange)
                .deadLetterRoutingKey(dlqRoutingKey)
                .build();
    }

    @Bean
    public Binding donacionesAsignadasBinding(Queue donacionesAsignadasQueue, DirectExchange logisticaExchange,
                                              @Value("${logistica.rabbit.routing-key}") String routingKey) {
        return BindingBuilder.bind(donacionesAsignadasQueue).to(logisticaExchange).with(routingKey);
    }

    @Bean
    public Queue donacionesAsignadasDlq(@Value("${logistica.rabbit.dlq}") String nombre) {
        return QueueBuilder.durable(nombre).build();
    }

    @Bean
    public Binding donacionesAsignadasDlqBinding(Queue donacionesAsignadasDlq, DirectExchange logisticaExchange,
                                                 @Value("${logistica.rabbit.dlq-routing-key}") String dlqRoutingKey) {
        return BindingBuilder.bind(donacionesAsignadasDlq).to(logisticaExchange).with(dlqRoutingKey);
    }
}