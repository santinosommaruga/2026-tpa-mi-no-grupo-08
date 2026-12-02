package ar.edu.utn.frba.ddsi.notificaciones.exceptions;

// El proveedor (SendGrid, Twilio) no pudo enviar la notificación. Es una falla pasajera:
// el mensaje se reintenta más tarde sobre la misma notificación (idNotificacion)
public class EnvioFallidoException extends RuntimeException {
  private final Long idNotificacion;

  public EnvioFallidoException(Long idNotificacion, String message) {
    super(message);
    this.idNotificacion = idNotificacion;
  }

  public Long getIdNotificacion() {
    return idNotificacion;
  }
}
