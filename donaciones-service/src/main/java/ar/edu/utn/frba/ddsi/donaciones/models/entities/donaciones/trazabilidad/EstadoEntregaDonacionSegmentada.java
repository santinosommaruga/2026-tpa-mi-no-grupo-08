package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.TipoEstadoDonacion;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
public class EstadoEntregaDonacionSegmentada {
    private Long id;
    private Long idDonacionSegmentada;
    private Long idCamion;
    private TipoEstadoDonacion estado;
    private String descripcion;
    private List<String> fotosEvidencia;
    private String personaQueRecibio;
    private LocalDateTime timestamp;
}
