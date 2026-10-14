package ar.edu.utn.frba.ddsi.dtos;

import ar.edu.utn.frba.ddsi.models.entities.Notificacion.MedioNotificacion;

public record AltaDonanteRequest(
        Long id,
        String nombreUsuario,
        String contacto,
        MedioNotificacion medioNotificacion
) {
}
