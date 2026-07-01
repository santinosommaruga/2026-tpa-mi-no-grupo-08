package ar.edu.utn.frba.ddsi.models.entities.Ruta;

import ar.edu.utn.frba.ddsi.models.entities.Ruta.Adapter.RutaAdapter;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Ruta {
    private Posicion posicionActual;
    private String origen;
    private String destino;
    private String indicaciones;
    private RutaAdapter rutaAdapter;

    public String calcularRuta(){
        return rutaAdapter.calcularRuta(origen, destino);
    }
}
