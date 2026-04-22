package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.EntidadBeneficiaria;
import lombok.Data;

import java.util.Arrays;
import java.util.List;

@Data
public class SolicitudNecesidad {
    private EntidadBeneficiaria entidadBeneficiaria;
    private List<ItemNecesidad> necesidades;
    private boolean urgente;

    public SolicitudNecesidad(EntidadBeneficiaria entidadBeneficiaria, List<ItemNecesidad> necesidades, boolean urgente) {
        this.entidadBeneficiaria = entidadBeneficiaria;
        this.necesidades = necesidades;
        this.urgente = urgente;
        this.entidadBeneficiaria.agregarSolicitudNecesidad(this);
        necesidades.forEach(necesidad -> necesidad.setSolicitudNecesidad(this));
    }

    public List<ItemNecesidad> agregarNecesidades(ItemNecesidad... items){
        this.necesidades.addAll(Arrays.asList(items));
        return this.necesidades;
    }
}
