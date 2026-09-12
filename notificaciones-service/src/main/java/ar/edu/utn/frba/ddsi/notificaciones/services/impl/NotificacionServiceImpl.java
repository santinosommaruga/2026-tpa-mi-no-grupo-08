package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.notificaciones.dto.notificacion.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters.NotificacionAdapter;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters.NotificacionAdapterFactory;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import org.springframework.stereotype.Service;

@Service
public class NotificacionServiceImpl implements NotificacionService {

  private final NotificacionAdapterFactory notificacionAdapterFactory;

  public NotificacionServiceImpl(NotificacionAdapterFactory notificacionAdapterFactory) {
    this.notificacionAdapterFactory = notificacionAdapterFactory;
  }

  @Override
  public void enviar(NotificacionRequest request) {
    Notificacion notificacion = new Notificacion(
        request.medioNotificacion(),
        request.destinatario(),
        request.mensaje()
    );
    NotificacionAdapter adapter = notificacionAdapterFactory.create(request.medioNotificacion());
    adapter.enviar(notificacion);
  }
}