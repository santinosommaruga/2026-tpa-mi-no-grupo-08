package ar.edu.utn.frba.ddsi.Services.impl;

import ar.edu.utn.frba.ddsi.DTOs.NotificacionRequest;
import ar.edu.utn.frba.ddsi.Services.NotificacionLogisticaService;
import ar.edu.utn.frba.ddsi.events.NotificacionPublisher;
import ar.edu.utn.frba.ddsi.models.entities.Contacto;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class NotificacionLogisticaServiceImpl implements NotificacionLogisticaService {

  private final ar.edu.utn.frba.ddsi.events.NotificacionPublisher notificacionPublisher;

  public NotificacionLogisticaServiceImpl(NotificacionPublisher notificacionPublisher) {
    this.notificacionPublisher = notificacionPublisher;
  }

  @Override
  public void notificarInicioRuta(List<Entrega> entregas) {
    String mensaje = "Tu donación está en camino. Seguí la entrega en: http://donatrack.com/mapa/";

    entregas.forEach(entrega -> {
      // Notificar a la entidad beneficiaria
      entrega.getEntidadBeneficiaria().getContactos().stream()
          .filter(Contacto::isPreferido)
          .findFirst()
          .ifPresent(c -> notificacionPublisher.publicar(new NotificacionRequest(
              c.getValor(), mensaje + entrega.getId(), c.getTipo().name())));

      // Notificar al donante
      entrega.getDonacion().getDonante().getContactos().stream()
          .filter(Contacto::isPreferido)
          .findFirst()
          .ifPresent(c -> notificacionPublisher.publicar(new NotificacionRequest(
              c.getValor(), mensaje + entrega.getId(), c.getTipo().name())));
    });
  }

  @Override
  public void notificarEntregaExitosa(Entrega entrega) {
    String mensaje = "La donación fue entregada exitosamente. "
        + "Camión: " + entrega.getCamion().getId()
        + ". Fecha: " + LocalDate.now()
        + ". Hora: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        + ". Comprobante de entrega N°: " + entrega.getId();

    entrega.getEntidadBeneficiaria().getContactos().stream()
        .filter(Contacto::isPreferido)
        .findFirst()
        .ifPresent(c -> notificacionPublisher.publicar(new NotificacionRequest(
            c.getValor(), mensaje, c.getTipo().name())));

    entrega.getDonacion().getDonante().getContactos().stream()
        .filter(Contacto::isPreferido)
        .findFirst()
        .ifPresent(c -> notificacionPublisher.publicar(new NotificacionRequest(
            c.getValor(), mensaje, c.getTipo().name())));
  }

  @Override
  public void notificarEntregaFallida(Entrega entrega, String motivo) {
    String mensaje = "La entrega no pudo concretarse. Motivo: " + motivo;

    entrega.getEntidadBeneficiaria().getContactos().stream()
        .filter(Contacto::isPreferido)
        .findFirst()
        .ifPresent(c -> notificacionPublisher.publicar(new NotificacionRequest(
            c.getValor(), mensaje, c.getTipo().name())));

    entrega.getDonacion().getDonante().getContactos().stream()
        .filter(Contacto::isPreferido)
        .findFirst()
        .ifPresent(c -> notificacionPublisher.publicar(new NotificacionRequest(
            c.getValor(), mensaje, c.getTipo().name())));

    // TODO: notificar a los administradores cuando exista el dominio
  }
}