package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.notificaciones.dto.notificacion.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.EnvioFallidoException;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.EstadoNotificacion;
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

  // Por HTTP: si el proveedor falla, la notificación queda FALLIDA y se ve en su historial
  @Override
  public void enviar(NotificacionRequest request) {
    intentarEnvio(request, null);
  }

  @Override
  public void enviarDesdeCola(NotificacionRequest request, Long idNotificacion) {
    Notificacion notificacion = intentarEnvio(request, idNotificacion);
    if (notificacion.getEstado() == EstadoNotificacion.FALLIDA) {
      throw new EnvioFallidoException(notificacion.getId(),
          "No se pudo enviar la notificación " + notificacion.getId() + " por " + notificacion.getMedio());
    }
  }

  // En un reintento se reusa la notificación: el historial muestra cada intento (EN_PROCESO, FALLIDA... ENVIADA)
  private Notificacion intentarEnvio(NotificacionRequest request, Long idNotificacion) {
    Notificacion notificacion = idNotificacion == null ? null
        : notificacionRepository.buscarConHistorial(idNotificacion).orElse(null);
    if (notificacion == null) {
      String mensajeFinal = templateRepository
          .findByTipo(request.tipo())
          .map(t -> t.aplicar(request.destinatario(), request.mensaje()))
          .orElse(request.mensaje());
      notificacion = new Notificacion(
          request.medio(),
          request.tipo(),
          request.destinatario(),
          mensajeFinal
      );
      notificacionRepository.save(notificacion);
    }

    notificacion.marcarComoEnProceso();
    NotificacionAdapter adapter = notificacionAdapterFactory.create(notificacion.getMedio());
    adapter.enviar(notificacion);
    notificacionRepository.save(notificacion);
    return notificacion;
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