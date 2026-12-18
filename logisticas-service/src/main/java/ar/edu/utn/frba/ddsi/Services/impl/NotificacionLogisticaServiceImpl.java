package ar.edu.utn.frba.ddsi.Services.impl;

import ar.edu.utn.frba.ddsi.Clients.AutenticacionClient;
import ar.edu.utn.frba.ddsi.DTOs.NotificacionRequest;
import ar.edu.utn.frba.ddsi.Services.NotificacionLogisticaService;
import ar.edu.utn.frba.ddsi.events.NotificacionPublisher;
import ar.edu.utn.frba.ddsi.models.entities.Contacto;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.ReportanteNoEntrega;
import ar.edu.utn.frba.ddsi.models.entities.TipoContacto;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class NotificacionLogisticaServiceImpl implements NotificacionLogisticaService {

  private static final Logger LOGGER = LoggerFactory.getLogger(NotificacionLogisticaServiceImpl.class);
  private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
  private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
  private static final String TIPO_NOTIFICACION = "GENERICO";

  private final NotificacionPublisher notificacionPublisher;
  private final String mapaUrl;
  // Respaldo: se usa solo si autenticación no responde
  private final List<String> mailsAdmins;
  private final AutenticacionClient autenticacionClient;
  private final String apiKey;

  public NotificacionLogisticaServiceImpl(NotificacionPublisher notificacionPublisher,
                                          AutenticacionClient autenticacionClient,
                                          @Value("${logistica.mapa-url}") String mapaUrl,
                                          @Value("${logistica.admins.emails:}") String mailsAdmins,
                                          @Value("${internos.api-key:}") String apiKey) {
    this.notificacionPublisher = notificacionPublisher;
    this.autenticacionClient = autenticacionClient;
    this.mapaUrl = mapaUrl;
    this.apiKey = apiKey;
    this.mailsAdmins = Arrays.stream(mailsAdmins.split(",")).map(String::trim).filter(mail -> !mail.isEmpty()).toList();
  }

  @Override
  public void notificarInicioRuta(Entrega entrega) {
    String mensaje = "Tu donación está en camino. Seguí la entrega en: " + mapaUrl + entrega.getRutaId();

    notificarInvolucrados(entrega, mensaje);
  }

  @Override
  public void notificarEntregaExitosa(Entrega entrega) {
    LocalDateTime fecha = entrega.getFechaEntrega() != null ? entrega.getFechaEntrega() : LocalDateTime.now();
    String comprobante = "La donación fue entregada exitosamente.\n\n"
        + "Camión: " + (entrega.getPatenteCamion() != null ? entrega.getPatenteCamion() : "-") + "\n"
        + "Fecha: " + fecha.format(FECHA) + "\n"
        + "Hora: " + fecha.format(HORA) + "\n"
        + "Comprobante de entrega N°: " + entrega.getCodigo();

    // La entidad recibe el comprobante; al donante, además, se le agradece
    if (entrega.getEntidadBeneficiaria() != null) {
      notificarContactoPreferido(entrega.getEntidadBeneficiaria().getContactos(), comprobante);
    }
    if (entrega.getDonacion() != null && entrega.getDonacion().getDonante() != null) {
      notificarContactoPreferido(entrega.getDonacion().getDonante().getContactos(),
          comprobante + "\n\n¡Gracias por tu donación! Gracias a vos, esta entrega ya llegó a quienes más la necesitan.");
    }
  }
  @Override
  public void notificarEntregaFallida(Entrega entrega, String motivo) {
    String reportadaPor = entrega.getNoEntregaReportadaPor() == ReportanteNoEntrega.CHOFER ? "el chofer en el destino" : "la entidad beneficiaria";
    String fecha = entrega.getFechaNoEntrega() == null ? "" : " el " + entrega.getFechaNoEntrega().format(FECHA) + " a las " + entrega.getFechaNoEntrega().format(HORA);
    String mensaje = "La entrega " + entrega.getCodigo() + " no pudo concretarse" + fecha + " (informado por " + reportadaPor + "). Motivo: " + motivo
        + ". La donación vuelve al depósito y se va a replanificar.";

    notificarInvolucrados(entrega, mensaje);
    mailsDeAdmins().forEach(mail -> publicar(new NotificacionRequest(mail, mensaje, TipoContacto.EMAIL.name(), TIPO_NOTIFICACION)));
  }

  // Los admins salen de autenticación, que es la dueña de los usuarios y roles.
  // Si no responde, se usa la lista configurada para que el aviso no se pierda
  private List<String> mailsDeAdmins() {
    try {
      List<String> mails = autenticacionClient.mailsDeAdmins(apiKey);
      if (mails != null && !mails.isEmpty()) return mails;
    } catch (Exception e) {
      LOGGER.warn("No se pudieron obtener los administradores de autenticación: {}", e.getMessage());
    }
    return mailsAdmins;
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
    if (contactos == null || contactos.isEmpty()) return;

    Contacto contacto = contactos.stream()
        .filter(Contacto::isPreferido)
        .findFirst()
        .orElse(contactos.get(0));
    publicar(new NotificacionRequest(contacto.getValor(), mensaje, contacto.getTipo().name(), TIPO_NOTIFICACION));
  }

  // Si RabbitMQ falla solo se loguea, el cambio de estado de la entrega ya quedó guardado
  private void publicar(NotificacionRequest request) {
    try {
      notificacionPublisher.publicar(request);
    } catch (AmqpException e) {
      LOGGER.warn("No se pudo publicar la notificación por {}: {}", request.medio(), e.getMessage());
    }
  }
}
