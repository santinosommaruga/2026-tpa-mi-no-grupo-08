package ar.edu.utn.frba.ddsi.models.entities.Donacion;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Donacion {
    private Long id;
    private Long peso;
    private Dimensiones dimensiones;
}
