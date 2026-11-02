package ar.edu.utn.frba.ddsi.donaciones.dto.notificacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.notificaciones.MedioNotificacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.notificaciones.TipoNotificacion;

public record NotificacionRequest(
    String destinatario,
    String mensaje,
    MedioNotificacion medio,
    TipoNotificacion tipo
) {}