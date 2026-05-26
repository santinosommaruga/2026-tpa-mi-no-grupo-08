package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.EntidadBeneficiaria;
import lombok.Data;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Data
public class SolicitudNecesidad {
    private Long id;
    private List<ItemNecesidad> necesidades;
    private LocalDate fechaRegistro;
    private TipoSolicitud tipoSolicitud;
    private Plazo plazo;

    public SolicitudNecesidad(Long id, List<ItemNecesidad> necesidades, TipoSolicitud tipoSolicitud, LocalDate fechaRegistro, Plazo plazo) {
        this.id = id;
        this.necesidades = necesidades;
        this.fechaRegistro = fechaRegistro;
        this.tipoSolicitud = tipoSolicitud;
        this.plazo = plazo;
    }
}
