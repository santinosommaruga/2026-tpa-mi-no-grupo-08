package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;

import java.util.List;
import java.util.Optional;

public interface DonacionRepository {
    List<Donacion> findAll();
    Optional<Donacion> findByID(Long id);
    Donacion save(Donacion donacion);
    void delete(Donacion donacion);
}
