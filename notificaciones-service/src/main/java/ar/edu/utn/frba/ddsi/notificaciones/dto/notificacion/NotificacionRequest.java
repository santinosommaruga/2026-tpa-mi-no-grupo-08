package ar.edu.utn.frba.ddsi.notificaciones.dto.notificacion;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.MedioNotificacion;

public record NotificacionRequest(
    String destinatario,
    String mensaje,
    MedioNotificacion medioNotificacion
) {
}