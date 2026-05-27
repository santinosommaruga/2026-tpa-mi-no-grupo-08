package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.GenericRepository;

import java.util.List;
import java.util.Optional;

public interface DonanteRepository extends GenericRepository<Donante> {
    List<Donante> saveAll(List<Donante> donantes);
    List<Donante> findByTipo(String tipo);
}
