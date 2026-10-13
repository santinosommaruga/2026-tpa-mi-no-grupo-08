package ar.edu.utn.frba.ddsi.donaciones.exceptions;

public class InvalidPasswordException extends RuntimeException {
    public InvalidPasswordException(String usuario) {
        super("Contraseña incorrecta para el usuario " + usuario);
    }
}
