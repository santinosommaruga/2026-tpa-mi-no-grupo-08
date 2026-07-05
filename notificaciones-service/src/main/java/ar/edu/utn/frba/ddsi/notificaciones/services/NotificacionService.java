package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.dto.notificacion.NotificacionRequest;

public interface NotificacionService {
  void enviar(NotificacionRequest request);
}