package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Categoria;

import java.util.List;

public interface CategoriaRepository{
    List<Categoria> findAll();
    List<Categoria> findByID(List<Long> ids);
    Categoria findByID(Long id);
    Categoria save(Categoria entidad);
    void delete(Long id);
    Categoria findOrCreateByName(String nombre);
}
