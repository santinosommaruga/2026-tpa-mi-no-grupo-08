package ar.edu.utn.frba.ddsi.DTOs;

public record NotificacionRequest(
    String destinatario,
    String mensaje,
    String medio,
    String tipo
) {
}