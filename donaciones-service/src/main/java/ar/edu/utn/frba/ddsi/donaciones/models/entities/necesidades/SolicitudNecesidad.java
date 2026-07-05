package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.EntidadBeneficiaria;
import lombok.Data;
import java.time.LocalDate;
@Data
public class SolicitudNecesidad {
    private Long id;
    private Long idEntidadSolicitante;
    private EstadoSolicitud estadoSolicitud;
    private TipoSolicitud tipoSolicitud;
    private LocalDate fechaRegistro;
    private Plazo plazo;

    public SolicitudNecesidad(Long idEntidadSolicitante, EstadoSolicitud estadoSolicitud, TipoSolicitud tipoSolicitud, Plazo plazo) {
        this.idEntidadSolicitante = idEntidadSolicitante;
        this.tipoSolicitud = tipoSolicitud;
        this.fechaRegistro = LocalDate.now();
        this.plazo = plazo;
        this.estadoSolicitud = estadoSolicitud;
    }
}
