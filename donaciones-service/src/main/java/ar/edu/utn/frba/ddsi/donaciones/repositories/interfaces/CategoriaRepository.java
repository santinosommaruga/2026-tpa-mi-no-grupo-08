package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;

import java.util.List;

public interface CategoriaRepository{
    Categoria create(String nombre);
    Categoria update(Long id, String nombre);
    List<Categoria> findAll();
    List<Categoria> findByID(List<Long> ids);
    Categoria findByID(Long id);
    Categoria findByName(String nombre);
    Categoria save(Categoria entidad);
    void delete(Long id);
}
