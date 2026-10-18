package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.notificaciones.dto.notificacion.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.EventoNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters.NotificacionAdapter;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters.NotificacionAdapterFactory;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.NotificacionRepository;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.TemplateNotificacionRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificacionServiceImpl implements NotificacionService {

  private final NotificacionAdapterFactory notificacionAdapterFactory;
  private final NotificacionRepository notificacionRepository;
  private final TemplateNotificacionRepository templateRepository;

  public NotificacionServiceImpl(NotificacionAdapterFactory notificacionAdapterFactory,
                                 NotificacionRepository notificacionRepository,
                                 TemplateNotificacionRepository templateRepository) {
    this.notificacionAdapterFactory = notificacionAdapterFactory;
    this.notificacionRepository = notificacionRepository;
    this.templateRepository = templateRepository;
  }

  @Override
  public void enviar(NotificacionRequest request) {
    String mensajeFinal = templateRepository
        .findByTipo(request.tipo())
        .map(t -> t.aplicar(request.destinatario(), request.mensaje()))
        .orElse(request.mensaje());

    Notificacion notificacion = new Notificacion(
        request.medio(),
        request.tipo(),
        request.destinatario(),
        mensajeFinal
    );
    notificacionRepository.save(notificacion);

    notificacion.marcarComoEnProceso();
    NotificacionAdapter adapter = notificacionAdapterFactory.create(request.medio());
    adapter.enviar(notificacion);
    notificacionRepository.save(notificacion);
  }

  @Override
  public List<Notificacion> listar() {
    return notificacionRepository.findAll();
  }

  @Override
  public List<EventoNotificacion> obtenerHistorial(Long id) {
    Notificacion notificacion = notificacionRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Notificación no encontrada con id: " + id));
    return notificacion.getHistorial();
  }

  @Override
  public List<Notificacion> listarPorDestinatario(String destinatario) {
    return notificacionRepository.findByDestinatario(destinatario);
  }
}