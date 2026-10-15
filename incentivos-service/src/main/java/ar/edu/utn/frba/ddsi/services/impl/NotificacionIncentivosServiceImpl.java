package ar.edu.utn.frba.ddsi.services.impl;

import ar.edu.utn.frba.ddsi.dtos.NotificacionRequest;
import ar.edu.utn.frba.ddsi.events.NotificacionPublisher;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.services.NotificacionIncentivosService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.stereotype.Service;

@Service
public class NotificacionIncentivosServiceImpl implements NotificacionIncentivosService {

  private static final Logger LOGGER = LoggerFactory.getLogger(NotificacionIncentivosServiceImpl.class);

  private final DonanteRepository donanteRepository;
  private final NotificacionPublisher notificacionPublisher;

  public NotificacionIncentivosServiceImpl(DonanteRepository donanteRepository, NotificacionPublisher notificacionPublisher) {
    this.donanteRepository = donanteRepository;
    this.notificacionPublisher = notificacionPublisher;
  }

  @Override
  public void notificarMisionCompletada(Long donanteId, Mision mision) {
    Donante donante = donanteRepository.findById(donanteId);
    publicar(new NotificacionRequest(
        donante.getContacto(),
        "¡Completaste una misión! Seguí donando para desbloquear la siguiente.",
        donante.getMedioNotificacion()
    ));
  }

  @Override
  public void notificarCambioCategoria(Long donanteId, Categoria nuevaCategoria) {
    Donante donante = donanteRepository.findById(donanteId);
    publicar(new NotificacionRequest(
        donante.getContacto(),
        "¡Subiste de categoría a " + nuevaCategoria.getTipoCategoria() + "!",
        donante.getMedioNotificacion()
    ));
  }

  // La notificación es un efecto secundario: si RabbitMQ falla no se corta la operación,
  // porque una excepción acá haría rollback del progreso del donante.
  private void publicar(NotificacionRequest request) {
    if (request.destinatario() == null || request.medioNotificacion() == null) {
      LOGGER.warn("El donante no tiene contacto o medio de notificación cargado; no se notifica");
      return;
    }
    try {
      notificacionPublisher.publicar(request);
    } catch (AmqpException e) {
      LOGGER.warn("No se pudo publicar la notificación a {}: {}", request.destinatario(), e.getMessage());
    }
  }
}
