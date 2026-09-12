package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.TipoEstadoNecesidad;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class EstadoNecesidad {
    private Long id;
    private Long idNecesidad;
    private LocalDateTime timestamp;
    private TipoEstadoNecesidad estadoNecesidad;
    private String descripcion;

}
