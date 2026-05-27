package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades;

import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.UpdateSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.EntidadBeneficiaria;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Data
public class SolicitudNecesidad {
    private Long id;
    private List<ItemNecesidad> necesidades;
    private TipoSolicitud tipoSolicitud;
    private LocalDate fechaRegistro;
    private Plazo plazo;

    public SolicitudNecesidad(List<ItemNecesidad> necesidades, TipoSolicitud tipoSolicitud, Plazo plazo) {
        this.necesidades = necesidades;
        this.tipoSolicitud = tipoSolicitud;
        this.fechaRegistro = LocalDate.now();
        this.plazo = plazo;
    }

    public void actualizar(TipoSolicitud tipoSolicitud, Plazo plazo, List<ItemNecesidad> necesidades) {
        this.necesidades = necesidades;
        this.tipoSolicitud = tipoSolicitud;
        this.plazo = plazo;
    }
}
