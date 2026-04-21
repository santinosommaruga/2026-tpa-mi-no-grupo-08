package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.SolicitudNecesidad;
import lombok.Data;

import java.util.Arrays;
import java.util.List;

@Data
public class EntidadBeneficiaria {
    private Long id;
    private String razonSocial;
    private String direccion;
    private List<PersonaHumana> representantes;
    private List<SolicitudNecesidad> necesidades;

    public EntidadBeneficiaria(Long id, String razonSocial, String direccion, List<PersonaHumana> representantes, List<SolicitudNecesidad> necesidades) {
        this.id = id;
        this.razonSocial = razonSocial;
        this.direccion = direccion;
        this.representantes = representantes;
        this.necesidades = necesidades;
    }

    public List<PersonaHumana> agregarRepresentantes(PersonaHumana... representantes){
        this.representantes.addAll(Arrays.asList(representantes));
        return this.representantes;
    }

    public List<SolicitudNecesidad> agregarSolicitudNecesidad(SolicitudNecesidad... solicitudes){
        this.necesidades.addAll(Arrays.asList(solicitudes));
        return this.necesidades;
    }

}
