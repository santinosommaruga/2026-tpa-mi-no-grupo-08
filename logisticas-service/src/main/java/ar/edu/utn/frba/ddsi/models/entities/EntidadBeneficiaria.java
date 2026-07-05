package ar.edu.utn.frba.ddsi.models.entities;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EntidadBeneficiaria {
    private Long id;
    private String direccion;
    private List<Contacto> contactos;
}
