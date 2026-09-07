package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class HistorialEstadoDonacion {
    private Long id;
    private EstadoDonacion estado;
    private LocalDateTime fechaHora;
    private String justificacion;
}