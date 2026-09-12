package ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class EntidadBeneficiaria {
    private Long id;
    private String razonSocial;
    private String direccion;
    private String telefono;
    private List<Representante> representantes;
}