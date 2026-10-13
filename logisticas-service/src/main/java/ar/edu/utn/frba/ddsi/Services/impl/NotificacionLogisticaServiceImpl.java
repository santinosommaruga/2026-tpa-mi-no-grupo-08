package ar.edu.utn.frba.ddsi.Services.impl;

import ar.edu.utn.frba.ddsi.DTOs.NotificacionRequest;
import ar.edu.utn.frba.ddsi.Services.NotificacionLogisticaService;
import ar.edu.utn.frba.ddsi.events.NotificacionPublisher;
import ar.edu.utn.frba.ddsi.models.entities.Contacto;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class NotificacionLogisticaServiceImpl implements NotificacionLogisticaService {

  private static final Logger LOGGER = LoggerFactory.getLogger(NotificacionLogisticaServiceImpl.class);

  private final ar.edu.utn.frba.ddsi.events.NotificacionPublisher notificacionPublisher;

  public NotificacionLogisticaServiceImpl(NotificacionPublisher notificacionPublisher) {
    this.notificacionPublisher = notificacionPublisher;
  }

  @Override
  public void notificarInicioRuta(Entrega entrega) {
    String mensaje = "Tu donación está en camino. Seguí la entrega en: http://donatrack.com/mapa/" + entrega.getId();

    notificarInvolucrados(entrega, mensaje);
  }

  @Override
  public void notificarEntregaExitosa(Entrega entrega) {
    String mensaje = "La donación fue entregada exitosamente. "
        + "Camión: " + (entrega.getCamion() != null ? entrega.getCamion().getId() : "-")
        + ". Fecha: " + LocalDate.now()
        + ". Hora: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        + ". Comprobante de entrega N°: " + entrega.getId();

    notificarInvolucrados(entrega, mensaje);
  }

  @Override
  public void notificarEntregaFallida(Entrega entrega, String motivo) {
    String mensaje = "La entrega no pudo concretarse. Motivo: " + motivo;

    notificarInvolucrados(entrega, mensaje);

    // TODO: notificar a los administradores cuando exista el dominio
  }

  // Notifica a la entidad beneficiaria y al donante por su contacto preferido
  private void notificarInvolucrados(Entrega entrega, String mensaje) {
    if (entrega.getEntidadBeneficiaria() != null) {
      notificarContactoPreferido(entrega.getEntidadBeneficiaria().getContactos(), mensaje);
    }
    if (entrega.getDonacion() != null && entrega.getDonacion().getDonante() != null) {
      notificarContactoPreferido(entrega.getDonacion().getDonante().getContactos(), mensaje);
    }
  }

  private void notificarContactoPreferido(List<Contacto> contactos, String mensaje) {
    if (contactos == null) return;

    contactos.stream()
        .filter(Contacto::isPreferido)
        .findFirst()
        .ifPresent(c -> publicar(new NotificacionRequest(c.getValor(), mensaje, c.getTipo().name())));
  }

  // La notificación es un efecto secundario: si RabbitMQ falla, el cambio de estado
  // de la entrega ya quedó guardado, así que se registra el error y no se corta la operación.
  private void publicar(NotificacionRequest request) {
    try {
      notificacionPublisher.publicar(request);
    } catch (AmqpException e) {
      LOGGER.warn("No se pudo publicar la notificación a {}: {}", request.destinatario(), e.getMessage());
    }
  }
}
