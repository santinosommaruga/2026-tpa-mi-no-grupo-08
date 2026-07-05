package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.itemDonacion;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class HistorialEstadoDonacion {
    private Long id;
    private EstadoItemDonacion estado;
    private LocalDateTime fechaHora;
    private String justificacion;
    private Long idDonacionSegmentada;
    //private Long idUsuario;

    public HistorialEstadoDonacion(Long idDonacionSegmentada, EstadoItemDonacion estado, LocalDateTime fechaHora, String justificacion) {
        this.estado = estado;
        this.fechaHora = fechaHora;
        this.justificacion = justificacion;
    }
}