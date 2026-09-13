package ar.edu.utn.frba.ddsi.donaciones.dto.notificacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.MedioNotificacion;

public record NotificacionRequest(
    String destinatario,
    String mensaje,
    MedioNotificacion medioNotificacion
) {
}