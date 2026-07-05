package ar.edu.utn.frba.ddsi.models.entities.Donacion;

import ar.edu.utn.frba.ddsi.models.entities.Donante;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Donacion {
    private Long id;
    private Long peso;
    private Dimensiones dimensiones;
    private Donante donante;
}
