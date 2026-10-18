package ar.edu.utn.frba.ddsi.frontendserver.clients;

import ar.edu.utn.frba.ddsi.frontendserver.dto.notificaciones.NotificacionDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;

import java.util.List;

// Le pega al servicio de notificaciones
@Component
public class NotificacionesClient extends ApiClient {

  public NotificacionesClient(@Value("${notificaciones.service.url:http://localhost:8085}") String baseUrl) {
    super(baseUrl, "Notificaciones");
  }

  public List<NotificacionDTO> listarPorDestinatario(String destinatario) {
    return llamar(() -> http.get()
        .uri("/notificaciones?destinatario={d}", destinatario)
        .retrieve()
        .body(new ParameterizedTypeReference<List<NotificacionDTO>>() {}));
  }
}
