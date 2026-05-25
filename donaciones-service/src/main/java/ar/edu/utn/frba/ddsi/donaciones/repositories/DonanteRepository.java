package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;

import java.util.Optional;

public interface DonanteRepository {
    Optional<Donante> findByID(Long id);
    Donante save(Donante donante);
    void delete(Donante donante);
}
