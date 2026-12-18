package ar.edu.utn.frba.ddsi.models.entities.Ruta;

import ar.edu.utn.frba.ddsi.Exceptions.EstadoInvalidoException;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

// Ruta de un camión para una jornada, tal como la devolvió el planificador externo
@Data
@NoArgsConstructor
@Document(collection = "ruta")
public class Ruta {
    @Id
    private String id;
    private String idPlanificacion;   // request_id del callback
    private String idRutaExterna;     // assignedRouteId
    @Indexed
    private String patenteCamion;
    private LocalDate fecha;
    private EstadoRuta estado;
    private String origen;
    private List<Parada> paradas = new ArrayList<>();   // ordenadas por número de parada
    private Double distanciaTotalKm;
    private Integer duracionTotalMins;
    private String horaInicioEstimada;
    private String horaFinEstimada;

    // Monitoreo en tiempo real
    private Posicion posicionActual;
    private LocalDateTime ultimaActualizacion;

    public void iniciar() {
        iniciar(Instant.now());
    }

    // El planificador calcula los horarios desde el inicio de la jornada (09:00). Al salir el camión,
    // todos los horarios estimados se corren a la hora real de salida y se mantienen los tiempos entre paradas
    public void iniciar(Instant salidaReal) {
        if (estado != EstadoRuta.PLANIFICADA)
            throw new EstadoInvalidoException("Solo se puede iniciar una ruta PLANIFICADA");
        this.estado = EstadoRuta.EN_CURSO;
        reprogramarDesde(salidaReal);
    }

    private void reprogramarDesde(Instant salidaReal) {
        Instant inicioPlanificado = instante(horaInicioEstimada);
        if (inicioPlanificado == null || salidaReal == null) return;   // sin horarios del planificador: no hay nada que correr
        Duration corrimiento = Duration.between(inicioPlanificado, salidaReal.truncatedTo(ChronoUnit.SECONDS));
        this.horaInicioEstimada = correr(horaInicioEstimada, corrimiento);
        this.horaFinEstimada = correr(horaFinEstimada, corrimiento);
        paradas.forEach(parada -> parada.setHoraLlegadaEstimada(correr(parada.getHoraLlegadaEstimada(), corrimiento)));
    }

    private static String correr(String hora, Duration corrimiento) {
        Instant instante = instante(hora);
        return instante == null ? hora : instante.plus(corrimiento).toString();
    }

    private static Instant instante(String hora) {
        if (hora == null || hora.isBlank()) return null;
        try {
            return OffsetDateTime.parse(hora).toInstant();
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public void finalizar() {
        if (estado == EstadoRuta.EN_CURSO) {
            this.estado = EstadoRuta.FINALIZADA;
        }
    }

    public void actualizarPosicion(Posicion posicion) {
        this.posicionActual = posicion;
        this.ultimaActualizacion = LocalDateTime.now();
    }
}
