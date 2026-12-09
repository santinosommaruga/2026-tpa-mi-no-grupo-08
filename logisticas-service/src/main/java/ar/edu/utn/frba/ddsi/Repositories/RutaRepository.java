package ar.edu.utn.frba.ddsi.Repositories;

import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;

import java.util.List;
import java.util.Optional;

public interface RutaRepository {
    List<Ruta> findAll();
    Ruta findById(String id);
    Optional<Ruta> findEnCursoPorPatente(String patente);
    Optional<Ruta> findActualPorPatente(String patente);
    boolean existe(String idPlanificacion, String idRutaExterna);
    boolean tieneRutaActiva(String patente);
    Ruta save(Ruta ruta);
    void delete(String id);
}
