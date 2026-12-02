package ar.edu.utn.frba.ddsi.exceptions;

// Un servicio del que dependemos no respondió. En el listener de RabbitMQ hace que el mensaje se reintente;
// en un endpoint HTTP se responde 503
public class ServicioNoDisponibleException extends RuntimeException {
    public ServicioNoDisponibleException(String servicio, Throwable causa) {
        super("El servicio de " + servicio + " no está disponible", causa);
    }
}
