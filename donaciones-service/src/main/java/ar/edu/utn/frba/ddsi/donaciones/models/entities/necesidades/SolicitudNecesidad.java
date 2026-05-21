package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.EntidadBeneficiaria;
import lombok.Data;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Data
public class SolicitudNecesidad {
    private EntidadBeneficiaria entidadBeneficiaria;
    private List<ItemNecesidad> necesidades;
    private LocalDate fechaRegistro;
    private TipoSolicitud tipoSolicitud;
    private Plazo plazo;

    public SolicitudNecesidad(EntidadBeneficiaria entidadBeneficiaria, List<ItemNecesidad> necesidades, TipoSolicitud tipoSolicitud, Plazo plazo) {
        this.entidadBeneficiaria = entidadBeneficiaria;
        this.necesidades = necesidades;
        this.fechaRegistro = LocalDate.now();
        this.tipoSolicitud = tipoSolicitud;
        this.plazo = plazo;
        this.entidadBeneficiaria.agregarSolicitudNecesidad(this);
    }

    public List<ItemNecesidad> agregarNecesidades(ItemNecesidad... items) {
        this.necesidades.addAll(Arrays.asList(items));
        return this.necesidades;
    }
}
