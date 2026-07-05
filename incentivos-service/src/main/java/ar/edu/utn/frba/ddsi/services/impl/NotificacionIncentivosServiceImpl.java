package ar.edu.utn.frba.ddsi.services.impl;

import ar.edu.utn.frba.ddsi.dtos.NotificacionRequest;
import ar.edu.utn.frba.ddsi.events.NotificacionPublisher;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.services.NotificacionIncentivosService;
import org.springframework.stereotype.Service;

@Service
public class NotificacionIncentivosServiceImpl implements NotificacionIncentivosService {

  private final DonanteRepository donanteRepository;
  private final NotificacionPublisher notificacionPublisher;

  public NotificacionIncentivosServiceImpl(DonanteRepository donanteRepository, NotificacionPublisher notificacionPublisher) {
    this.donanteRepository = donanteRepository;
    this.notificacionPublisher = notificacionPublisher;
  }

  @Override
  public void notificarMisionCompletada(Long donanteId, Mision mision) {
    Donante donante = donanteRepository.findById(donanteId);
    notificacionPublisher.publicar(new NotificacionRequest(
        donante.getContacto(),
        "¡Completaste una misión! Seguí donando para desbloquear la siguiente.",
        donante.getMedioNotificacion()
    ));
  }

  @Override
  public void notificarCambioCategoria(Long donanteId, Categoria nuevaCategoria) {
    Donante donante = donanteRepository.findById(donanteId);
    notificacionPublisher.publicar(new NotificacionRequest(
        donante.getContacto(),
        "¡Subiste de categoría a " + nuevaCategoria.getClass().getSimpleName() + "!",
        donante.getMedioNotificacion()
    ));
  }
}