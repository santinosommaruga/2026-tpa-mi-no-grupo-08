package ar.edu.utn.frba.ddsi.autenticacion.exceptions;

/** Se pidió registrarse (por ejemplo con Google) con un perfil que no se puede elegir en el registro público. */
public class PerfilNoPermitidoException extends RuntimeException {
  public PerfilNoPermitidoException(String message) {
    super(message);
  }
}
