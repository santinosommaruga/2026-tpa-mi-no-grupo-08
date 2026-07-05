package ar.edu.utn.frba.ddsi.models.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Camion {
    private Long id;
    private String patente;
    private Integer capacidadVolumen;
    private Integer altura;
    private Integer capacidadCarga;
}
