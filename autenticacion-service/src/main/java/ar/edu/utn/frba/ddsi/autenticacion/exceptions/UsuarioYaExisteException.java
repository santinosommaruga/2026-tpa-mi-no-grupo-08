package ar.edu.utn.frba.ddsi.autenticacion.exceptions;

// Se pidió registrar un usuario solo si no existía y ya hay uno con ese mail
public class UsuarioYaExisteException extends RuntimeException {
    public UsuarioYaExisteException(String mail) {
        super("Ya existe un usuario con el mail " + mail);
    }
}
