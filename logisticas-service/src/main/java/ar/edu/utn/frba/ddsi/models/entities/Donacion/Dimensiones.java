package ar.edu.utn.frba.ddsi.models.entities.Donacion;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Dimensiones {
    private Double alto;
    private Double ancho;
    private Double profundidad;

    public double getVolumen() {
        if (alto == null || ancho == null || profundidad == null) {
            return 0;
        }
        return alto * ancho * profundidad;
    }
}
