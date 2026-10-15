package ar.edu.utn.frba.ddsi.frontendserver.exceptions;

// La API respondió con un error (400, 404, 409...). El mensaje es el que devuelve el servicio.
public class ApiException extends RuntimeException {
    private final int status;

    public ApiException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }

    public boolean esConflicto() {
        return status == 409;
    }
}
