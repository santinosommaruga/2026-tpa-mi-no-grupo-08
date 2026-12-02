package ar.edu.utn.frba.ddsi.events;

import ar.edu.utn.frba.ddsi.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.exceptions.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;

// Cuando un mensaje agota los reintentos rápidos (por ejemplo porque donaciones está caído), no se descarta:
// va a la cola de espera, y cuando se le vence el tiempo RabbitMQ lo devuelve a la cola principal.
// Así se sigue reintentando cada tanto hasta que el servicio vuelve. Pasado el máximo, va a la cola de errores
public class ReintentoConEsperaRecoverer implements MessageRecoverer {
  static final String HEADER_REINTENTOS = "x-reintentos";
  private static final Logger LOGGER = LoggerFactory.getLogger(ReintentoConEsperaRecoverer.class);

  private final RabbitTemplate rabbitTemplate;
  private final String colaEspera;
  private final String exchange;
  private final String dlqRoutingKey;
  private final int maxReintentos;

  public ReintentoConEsperaRecoverer(RabbitTemplate rabbitTemplate, String colaEspera, String exchange,
                                     String dlqRoutingKey, int maxReintentos) {
    this.rabbitTemplate = rabbitTemplate;
    this.colaEspera = colaEspera;
    this.exchange = exchange;
    this.dlqRoutingKey = dlqRoutingKey;
    this.maxReintentos = maxReintentos;
  }

  @Override
  public void recover(Message message, Throwable cause) {
    Object previos = message.getMessageProperties().getHeader(HEADER_REINTENTOS);
    int reintento = previos instanceof Number n ? n.intValue() + 1 : 1;
    message.getMessageProperties().setHeader(HEADER_REINTENTOS, reintento);
    String motivo = cause.getCause() != null ? cause.getCause().getMessage() : cause.getMessage();

    if (esDefinitivo(cause)) {
      LOGGER.error("El mensaje falló por un error que no se arregla reintentando ({}). Va a la cola de errores", motivo);
      rabbitTemplate.send(exchange, dlqRoutingKey, message);
    } else if (reintento <= maxReintentos) {
      LOGGER.warn("No se pudo procesar el mensaje ({}). Va a la cola de espera, reintento {} de {}",
          motivo, reintento, maxReintentos);
      // Exchange por defecto ("") + nombre de la cola: llega directo a la cola de espera
      rabbitTemplate.send("", colaEspera, message);
    } else {
      LOGGER.error("El mensaje agotó los {} reintentos ({}). Va a la cola de errores para revisarlo",
          maxReintentos, motivo);
      rabbitTemplate.send(exchange, dlqRoutingKey, message);
    }
  }

  // Un donante que no existe o un dato inválido no se arreglan esperando: no tiene sentido reintentarlos
  private boolean esDefinitivo(Throwable cause) {
    for (Throwable t = cause; t != null; t = t.getCause()) {
      if (t instanceof ResourceNotFoundException || t instanceof ConflictException || t instanceof IllegalArgumentException) {
        return true;
      }
    }
    return false;
  }
}
