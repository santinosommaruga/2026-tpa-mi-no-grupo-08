package ar.edu.utn.frba.ddsi.Repositories;

import ar.edu.utn.frba.ddsi.DTOs.RutaDTO;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;

import java.util.List;

public interface RutaRepository {
    List<Ruta> traerRutas();

    RutaDTO traerRuta();

    void crearRuta(Ruta ruta);

    void modifcarRuta(long id, RutaDTO ruta);
}
