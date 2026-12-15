package ar.edu.utn.frba.ddsi.dtos;

import ar.edu.utn.frba.ddsi.models.entities.Notificacion.MedioNotificacion;
import com.fasterxml.jackson.annotation.JsonProperty;

public record NotificacionRequest(
    String destinatario,
    String mensaje,
    // Notificaciones espera este dato con el nombre "medio": con otro nombre lo recibía vacío y no se enviaba
    @JsonProperty("medio") MedioNotificacion medioNotificacion
) {
}