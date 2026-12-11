package ar.edu.utn.frba.ddsi.frontendserver.services;

import ar.edu.utn.frba.ddsi.frontendserver.clients.NotificacionesClient;
import ar.edu.utn.frba.ddsi.frontendserver.dto.notificaciones.NotificacionDTO;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

// Notificaciones del usuario logueado
@Service
public class NotificacionesService {
  private final NotificacionesClient notificacionesClient;

  public NotificacionesService(NotificacionesClient notificacionesClient) {
    this.notificacionesClient = notificacionesClient;
  }

  // Ordenadas de más nueva a más vieja (por fecha de creación: una notificación que falló no tiene fecha de envío)
  public List<NotificacionDTO> notificacionesDelUsuario(String destinatario) {
    // Sin destinatario el servicio de notificaciones devuelve las de todos: acá no se consulta
    if (destinatario == null || destinatario.isBlank()) {
      return List.of();
    }
    return notificacionesClient.listarPorDestinatario(destinatario).stream()
        .sorted(Comparator.comparing(NotificacionDTO::fechaAlta,
            Comparator.nullsLast(Comparator.reverseOrder())))
        .toList();
  }
}