package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;

import java.util.List;
import java.util.Optional;

public interface DonanteRepository {
    List<Donante> findAll(String tipo);
    Optional<Donante> findByID(Long id);
    Donante save(Donante donante);
    List<Donante> saveAll(List<Donante> donantes);
    void delete(Donante donante);
}
