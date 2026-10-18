package ar.edu.utn.frba.ddsi.notificaciones.controllers;

import ar.edu.utn.frba.ddsi.notificaciones.dto.notificacion.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.EventoNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notificaciones")
public class NotificacionController {

  private final NotificacionService notificacionService;

  public NotificacionController(NotificacionService notificacionService) {
    this.notificacionService = notificacionService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public void enviar(@RequestBody NotificacionRequest request) {
    notificacionService.enviar(request);
  }

  @GetMapping
  public List<Notificacion> listar(@RequestParam(required = false) String destinatario) {
    if (destinatario != null && !destinatario.isBlank()) {
      return notificacionService.listarPorDestinatario(destinatario);
    }
    return notificacionService.listar();
  }

  @GetMapping("/{id}/historial")
  public List<EventoNotificacion> historial(@PathVariable Long id) {
    return notificacionService.obtenerHistorial(id);
  }
}