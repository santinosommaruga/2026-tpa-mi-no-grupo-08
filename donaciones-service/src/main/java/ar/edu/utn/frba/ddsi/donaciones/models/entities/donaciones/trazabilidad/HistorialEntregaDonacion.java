package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
public class HistorialEntregaDonacion {
    private Long id;
    private Long idCamion;
    private EstadoDonacion estado;
    private String justificacion;
    private List<String> fotosEvidencia;
    private String personaQueRecibio;
    private LocalDateTime fechaHora;
}
