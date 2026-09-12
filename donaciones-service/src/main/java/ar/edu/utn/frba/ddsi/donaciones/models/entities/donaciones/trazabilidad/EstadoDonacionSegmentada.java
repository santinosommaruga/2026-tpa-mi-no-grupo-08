package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class EstadoDonacionSegmentada {
    private Long id;
    private Long idDonacionSegmentada;
    private TipoEstadoDonacion estado;
    private LocalDateTime timestamp;
    private String descripcion;
}