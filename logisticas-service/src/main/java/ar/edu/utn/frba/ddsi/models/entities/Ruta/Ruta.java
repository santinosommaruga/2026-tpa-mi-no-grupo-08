package ar.edu.utn.frba.ddsi.models.entities.Ruta;

import ar.edu.utn.frba.ddsi.models.entities.Ruta.Adapter.RutaAdapter;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "ruta")
public class Ruta {
    private String id;
    private Posicion posicionActual;
    private String origen;
    private String destino;
    private String indicaciones;

    //TODO: hay que ver que se hace con el adapter por que asi se esta persistiendo
    // se tiene que poner directo en el service me parece.
    // le puedo poner Transient para que se guarde como NULL pero despues explotaria todo
    @Transient
    private RutaAdapter rutaAdapter;

    public String calcularRuta(){
        return rutaAdapter.calcularRuta(origen, destino);
    }
}
