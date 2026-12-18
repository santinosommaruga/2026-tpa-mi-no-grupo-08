package ar.edu.utn.frba.ddsi.frontendserver.services;

import ar.edu.utn.frba.ddsi.frontendserver.clients.NotificacionesClient;
import ar.edu.utn.frba.ddsi.frontendserver.dto.notificaciones.NotificacionDTO;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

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

  // Las de varios destinatarios juntas: una entidad recibe avisos en cualquiera de sus contactos
  // (mail, teléfono o WhatsApp de cada representante, o el teléfono de la entidad).
  // Si una notificación aparece en dos destinatarios, se muestra una sola vez
  public List<NotificacionDTO> notificacionesDe(Collection<String> destinatarios) {
    Map<Long, NotificacionDTO> porId = new LinkedHashMap<>();
    destinatarios.stream()
        .filter(Objects::nonNull)
        .map(String::trim)
        .filter(d -> !d.isBlank())
        .distinct()
        .flatMap(d -> notificacionesClient.listarPorDestinatario(d).stream())
        .forEach(n -> porId.putIfAbsent(n.id(), n));
    return porId.values().stream()
        .sorted(Comparator.comparing(NotificacionDTO::fechaAlta,
            Comparator.nullsLast(Comparator.reverseOrder())))
        .toList();
  }
}
