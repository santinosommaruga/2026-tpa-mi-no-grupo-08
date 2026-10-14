package ar.edu.utn.frba.ddsi.models.entities.Ruta;

import ar.edu.utn.frba.ddsi.Exceptions.EstadoInvalidoException;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
        if (estado != EstadoRuta.PLANIFICADA)
            throw new EstadoInvalidoException("Solo se puede iniciar una ruta PLANIFICADA");
        this.estado = EstadoRuta.EN_CURSO;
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
