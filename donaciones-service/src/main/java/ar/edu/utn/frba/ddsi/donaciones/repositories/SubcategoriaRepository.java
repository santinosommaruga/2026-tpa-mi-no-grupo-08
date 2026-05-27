package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Subcategoria;

import java.util.List;
import java.util.Optional;

public interface SubcategoriaRepository {
    List<Subcategoria> findAll();
    Optional<Subcategoria> findByID(Long id);
    Subcategoria save(Subcategoria subcategoria);
    void delete(Subcategoria subcategoria);
}
