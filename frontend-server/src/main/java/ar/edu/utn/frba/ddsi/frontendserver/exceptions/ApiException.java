package ar.edu.utn.frba.ddsi.frontendserver.exceptions;

// El servicio respondió con error; el mensaje es el que mandó el servicio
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
