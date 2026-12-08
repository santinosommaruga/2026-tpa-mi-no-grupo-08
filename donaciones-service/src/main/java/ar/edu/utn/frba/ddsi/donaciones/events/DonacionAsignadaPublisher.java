package ar.edu.utn.frba.ddsi.donaciones.events;

import ar.edu.utn.frba.ddsi.donaciones.dto.logistica.DonacionAsignadaEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class DonacionAsignadaPublisher {
    private static final Logger LOGGER = LoggerFactory.getLogger(DonacionAsignadaPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public DonacionAsignadaPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${logistica.rabbit.exchange}") String exchange,
            @Value("${logistica.rabbit.routing-key}") String routingKey
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    @TransactionalEventListener
    public void publicar(DonacionAsignadaEvent evento) {
        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, evento);
        } catch (AmqpException e) {
            LOGGER.warn("No se pudo avisar a logística la asignación de la donación {}: {}", evento.idDonacion(), e.getMessage());
        }
    }
}