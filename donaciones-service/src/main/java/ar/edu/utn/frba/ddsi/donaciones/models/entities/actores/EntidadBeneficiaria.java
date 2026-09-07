package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores;

import lombok.Data;

import java.util.List;

@Data
public class EntidadBeneficiaria {
    private Long id;
    private String razonSocial;
    private String direccion;
    private List<Long> representantesID;

    public EntidadBeneficiaria(String razonSocial, String direccion, List<Long> representantesID) {
        this.razonSocial = razonSocial;
        this.direccion = direccion;
        this.representantesID = representantesID;
    }
}