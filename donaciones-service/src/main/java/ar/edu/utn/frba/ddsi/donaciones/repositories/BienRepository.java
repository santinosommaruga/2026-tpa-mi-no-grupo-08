package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;

import java.util.List;
import java.util.Optional;

public interface BienRepository {
    List<Bien> findAll();
    Optional<Bien> findByID(Long id);
    Bien save(Bien necesidad);
    void delete(Bien necesidad);
}
