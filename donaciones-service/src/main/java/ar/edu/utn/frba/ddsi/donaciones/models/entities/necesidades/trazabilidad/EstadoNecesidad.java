package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class EstadoNecesidad {
    private Long id;
    private Long idNecesidad;
    private LocalDateTime timestamp;
    private ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.EstadoNecesidad estadoNecesidad;
    private String descripcion;

}
