package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.EstadoNecesidad;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class HistorialEstadoNecesidad {
    private Long id;
    private Long idNecesidad;
    private LocalDateTime timestamp;
    private EstadoNecesidad estadoNecesidad;
    private String descripcion;

}
