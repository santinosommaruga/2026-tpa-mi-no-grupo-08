package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;

import java.util.Optional;

public interface RepresentanteRepository {
    Optional<Representante> findByID(Long id);
}
