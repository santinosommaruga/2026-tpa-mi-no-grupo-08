package ar.edu.utn.frba.ddsi.models.entities.Ruta.Adapter;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RutaAdapterConcretoComponenteCalculador implements RutaAdapter {

    private ComponenteCalculador adaptada;

    @Override
    public String calcularRuta(String origen, String destino){
        return adaptada.calcular(origen, destino);
    }
}
