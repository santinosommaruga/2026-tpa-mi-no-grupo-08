package ar.edu.utn.frba.ddsi.models.entities;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EntidadBeneficiaria {
    private Long id;
    private String direccion;
    private double latitud;
    private double longitud;
    private List<Contacto> contactos;
    public EntidadBeneficiaria(Long id, String direccion, double latitud, double longitud) {
        this.id = id;
        this.direccion = direccion;
        this.latitud = latitud;
        this.longitud = longitud;
    }
}
