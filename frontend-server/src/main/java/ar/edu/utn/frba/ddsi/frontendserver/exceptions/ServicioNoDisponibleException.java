package ar.edu.utn.frba.ddsi.frontendserver.exceptions;

// El servicio está caído o no se puede conectar
public class ServicioNoDisponibleException extends RuntimeException {
    public ServicioNoDisponibleException(String servicio) {
        super("El servicio de " + servicio + " no está disponible en este momento. Probá de nuevo en unos minutos.");
    }
}
