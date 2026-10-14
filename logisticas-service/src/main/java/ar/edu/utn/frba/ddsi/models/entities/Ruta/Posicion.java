package ar.edu.utn.frba.ddsi.models.entities.Ruta;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Posicion {
    private Double latitud;
    private Double longitud;
}
