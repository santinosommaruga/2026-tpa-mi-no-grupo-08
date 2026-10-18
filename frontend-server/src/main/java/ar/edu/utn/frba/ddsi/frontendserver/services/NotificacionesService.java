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

  // Ordenadas de más nueva a más vieja
  public List<NotificacionDTO> notificacionesDelUsuario(String destinatario) {
    return notificacionesClient.listarPorDestinatario(destinatario).stream()
        .sorted(Comparator.comparing(NotificacionDTO::fechaEnviado,
            Comparator.nullsLast(Comparator.reverseOrder())))
        .toList();
  }
}
