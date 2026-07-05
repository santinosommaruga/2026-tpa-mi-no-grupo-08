package ar.edu.utn.frba.ddsi.models.entities;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Camion {
    private Long id;
    private String patente;
    private Integer capacidadVolumen;
    private Integer altura;
    private Integer capacidadCarga;
}
