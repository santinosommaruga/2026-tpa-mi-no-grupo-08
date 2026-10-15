package ar.edu.utn.frba.ddsi.frontendserver.exceptions;

// No se pudo conectar con un servicio del backend (caído o sin red)
public class ServicioNoDisponibleException extends RuntimeException {
    public ServicioNoDisponibleException(String servicio) {
        super("El servicio de " + servicio + " no está disponible en este momento. Probá de nuevo en unos minutos.");
    }
}
