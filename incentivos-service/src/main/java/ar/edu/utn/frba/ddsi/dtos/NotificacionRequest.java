package ar.edu.utn.frba.ddsi.dtos;

import ar.edu.utn.frba.ddsi.models.entities.Notificacion.MedioNotificacion;

public record NotificacionRequest(
    String destinatario,
    String mensaje,
    MedioNotificacion medioNotificacion
) {
}