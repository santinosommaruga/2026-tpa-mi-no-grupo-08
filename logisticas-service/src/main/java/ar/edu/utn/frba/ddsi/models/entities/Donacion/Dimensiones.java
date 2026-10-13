package ar.edu.utn.frba.ddsi.models.entities.Donacion;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Dimensiones {
    private Integer alura;
    private Integer anchura;
    private Integer profundidad;

    public double getVolumen() {
        return (double) alura * anchura * profundidad;
    }
}
