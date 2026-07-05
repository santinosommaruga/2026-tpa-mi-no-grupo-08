package ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;

public interface NotificacionAdapter {
  void enviar(Notificacion notificacion);
}