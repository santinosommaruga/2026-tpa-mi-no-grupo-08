package ar.edu.utn.frba.ddsi.models.entities.Ruta;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Parada {
    private Integer numero;
    private String codigoEntrega;
    private String idEntrega;
    private String horaLlegadaEstimada;
}
