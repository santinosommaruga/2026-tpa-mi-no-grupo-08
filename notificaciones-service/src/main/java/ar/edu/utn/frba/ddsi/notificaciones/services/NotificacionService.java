package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.dto.notificacion.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.EventoNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;

import java.util.List;

public interface NotificacionService {
  void enviar(NotificacionRequest request);
  List<Notificacion> listar();
  List<EventoNotificacion> obtenerHistorial(Long id);
  List<Notificacion> listarPorDestinatario(String destinatario);
}