package ar.edu.utn.frba.ddsi.notificaciones.events;

import ar.edu.utn.frba.ddsi.notificaciones.dto.notificacion.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.EnvioFallidoException;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import com.rabbitmq.client.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class NotificacionListener {
  private static final Logger LOGGER = LoggerFactory.getLogger(NotificacionListener.class);

  private final NotificacionService notificacionService;
  private final ReintentoConEspera reintentoConEspera;

  public NotificacionListener(NotificacionService notificacionService, ReintentoConEspera reintentoConEspera) {
    this.notificacionService = notificacionService;
    this.reintentoConEspera = reintentoConEspera;
  }

  // Ack manual: el mensaje sale de la cola solo cuando la notificación se envió, quedó en espera
  // para reintentarse o se mandó a la cola de errores
  @RabbitListener(queues = "${notificaciones.rabbit.queue}")
  public void onNotificacion(
      NotificacionRequest request,
      Message message,
      Channel channel,
      @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag
  ) throws Exception {
    try {
      notificacionService.enviarDesdeCola(request, ReintentoConEspera.idNotificacion(message));
      channel.basicAck(deliveryTag, false);
    } catch (EnvioFallidoException e) {
      // El proveedor (SendGrid, Twilio) falló: se reintenta más tarde sobre la misma notificación
      reintentoConEspera.reintentar(message, e.getIdNotificacion(), e.getMessage(), channel, deliveryTag);
    } catch (BusinessException | IllegalArgumentException | NullPointerException e) {
      // Datos inválidos (por ejemplo, sin medio de notificación): reintentar no lo arregla
      LOGGER.error("Notificación inválida, va a la cola de errores: {}", e.getMessage());
      channel.basicNack(deliveryTag, false, false);
    } catch (Exception e) {
      // Cualquier otra falla (por ejemplo, la base caída) también es pasajera
      reintentoConEspera.reintentar(message, ReintentoConEspera.idNotificacion(message),
          "Error procesando la notificación: " + e.getMessage(), channel, deliveryTag);
    }
  }
}
