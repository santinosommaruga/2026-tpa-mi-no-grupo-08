package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores;

import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.UpdateEntidadBeneficiariaRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.SolicitudNecesidad;
import lombok.Data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Data
public class EntidadBeneficiaria {
    private Long id;
    private String razonSocial;
    private String direccion;
    private List<Representante> representantes;
    private List<SolicitudNecesidad> solicitudes;

    public EntidadBeneficiaria(Long id, String razonSocial, String direccion, List<Representante> representantes) {
        this.id = id;
        this.razonSocial = razonSocial;
        this.direccion = direccion;
        this.representantes = representantes;
        this.solicitudes = new ArrayList<>();
    }
    public EntidadBeneficiaria(String razonSocial, String direccion, List<Representante> representantes, List<SolicitudNecesidad> solicitudes) {
        this.razonSocial = razonSocial;
        this.direccion = direccion;
        this.representantes = representantes;
        this.solicitudes = solicitudes;
    }
    public List<SolicitudNecesidad> agregarSolicitudNecesidad(SolicitudNecesidad... solicitudes){
        this.solicitudes.addAll(Arrays.asList(solicitudes));
        return this.solicitudes;
    }

    public void actualizar(UpdateEntidadBeneficiariaRequest request, List<Representante> representantes, List<SolicitudNecesidad> solicitudes) {
        this.razonSocial = request.razonSocial();
        this.direccion = request.direccion();
        this.representantes = representantes;
        this.solicitudes = solicitudes;
    }
}