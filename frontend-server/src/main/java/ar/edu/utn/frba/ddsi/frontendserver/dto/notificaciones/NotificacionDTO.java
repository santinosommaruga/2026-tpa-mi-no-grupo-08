package ar.edu.utn.frba.ddsi.frontendserver.dto.notificaciones;

import java.time.LocalDateTime;

public record NotificacionDTO(
    Long id,
    String medio,
    String tipo,
    String destinatario,
    String mensaje,
    String estado,
    LocalDateTime fechaEnviado,
    LocalDateTime fechaAlta
) {}
