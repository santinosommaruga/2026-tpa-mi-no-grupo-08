package ar.edu.utn.frba.ddsi.donaciones.exceptions;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
    public ResourceNotFoundException(String nombreCampo, String id) {super("No se encontró el " + nombreCampo + " con id " + id);}
}
