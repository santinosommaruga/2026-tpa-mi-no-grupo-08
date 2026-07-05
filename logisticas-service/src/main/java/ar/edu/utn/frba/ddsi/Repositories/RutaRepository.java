package ar.edu.utn.frba.ddsi.Repositories;

import ar.edu.utn.frba.ddsi.DTOs.RutaDTO;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;

import java.util.List;

public interface RutaRepository {
    List<Ruta> traerRutas();
    RutaDTO traerRuta(long id);
    void crearRuta(Ruta ruta);
    void modifcarRuta(long id, RutaDTO ruta);
    void iniciarRuta(long id, RutaDTO ruta);
    Ruta findById(long id);
    Ruta save(Ruta ruta);
    void delete(Long id);
}
