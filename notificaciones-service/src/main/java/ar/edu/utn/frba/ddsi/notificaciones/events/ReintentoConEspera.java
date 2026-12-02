package ar.edu.utn.frba.ddsi.notificaciones.events;

import com.rabbitmq.client.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;

// Un envío que falló por algo pasajero (el proveedor de mail caído) no se descarta: va a la cola de espera
// y cuando se le vence el tiempo RabbitMQ lo devuelve a la cola principal. Se reintenta así hasta que el
// proveedor vuelve. Pasado el máximo de reintentos, va a la cola de errores (.dlq) para revisarlo
@Component
public class ReintentoConEspera {
  static final String HEADER_REINTENTOS = "x-reintentos";
  static final String HEADER_NOTIFICACION = "x-notificacion-id";
  private static final Logger LOGGER = LoggerFactory.getLogger(ReintentoConEspera.class);

  private final RabbitTemplate rabbitTemplate;
  private final String colaEspera;
  private final int maxReintentos;

  public ReintentoConEspera(RabbitTemplate rabbitTemplate,
                            @Value("${notificaciones.rabbit.queue}.espera") String colaEspera,
                            @Value("${notificaciones.rabbit.max-reintentos}") int maxReintentos) {
    this.rabbitTemplate = rabbitTemplate;
    this.colaEspera = colaEspera;
    this.maxReintentos = maxReintentos;
  }

  // idNotificacion: la notificación que ya se creó, para reusarla en el próximo intento (puede ser null)
  public void reintentar(Message message, Long idNotificacion, String motivo, Channel channel, long deliveryTag) throws IOException {
    Object previos = message.getMessageProperties().getHeader(HEADER_REINTENTOS);
    int reintento = previos instanceof Number n ? n.intValue() + 1 : 1;

    if (reintento > maxReintentos) {
      LOGGER.error("La notificación agotó los {} reintentos ({}). Va a la cola de errores", maxReintentos, motivo);
      channel.basicNack(deliveryTag, false, false);
      return;
    }

    message.getMessageProperties().setHeader(HEADER_REINTENTOS, reintento);
    if (idNotificacion != null) {
      message.getMessageProperties().setHeader(HEADER_NOTIFICACION, idNotificacion);
    }
    try {
      // Exchange por defecto ("") + nombre de la cola: llega directo a la cola de espera
      rabbitTemplate.send("", colaEspera, message);
    } catch (RuntimeException e) {
      // No se pudo dejar en espera: se devuelve a la cola principal para no perderlo
      LOGGER.warn("No se pudo mandar la notificación a la cola de espera: {}", e.getMessage());
      channel.basicNack(deliveryTag, false, true);
      return;
    }
    channel.basicAck(deliveryTag, false);
    LOGGER.warn("{}. Va a la cola de espera, reintento {} de {}", motivo, reintento, maxReintentos);
  }

  public static Long idNotificacion(Message message) {
    Object id = message.getMessageProperties().getHeader(HEADER_NOTIFICACION);
    return id instanceof Number n ? n.longValue() : null;
  }
}
