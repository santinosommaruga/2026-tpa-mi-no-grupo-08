package ar.edu.utn.frba.ddsi.notificaciones.dto.notificacion;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.MedioNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoNotificacion;

public record NotificacionRequest(
    String destinatario,
    String mensaje,
    MedioNotificacion medio,
    TipoNotificacion tipo
) {}