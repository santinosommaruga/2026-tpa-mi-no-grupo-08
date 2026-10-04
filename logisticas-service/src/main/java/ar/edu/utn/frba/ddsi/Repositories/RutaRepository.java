package ar.edu.utn.frba.ddsi.Repositories;

import ar.edu.utn.frba.ddsi.DTOs.RutaDTO;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;

import java.util.List;

public interface RutaRepository {
    List<Ruta> traerRutas();
    RutaDTO traerRuta(String id);
    void crearRuta(Ruta ruta);
    void modifcarRuta(String id, RutaDTO ruta);
    void iniciarRuta(String id, RutaDTO ruta);
    Ruta findById(String id);
    Ruta save(Ruta ruta);
    void delete(String id);
}
