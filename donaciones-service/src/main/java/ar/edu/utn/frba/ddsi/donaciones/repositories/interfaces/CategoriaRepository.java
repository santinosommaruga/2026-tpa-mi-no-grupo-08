package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;

import java.util.List;

public interface CategoriaRepository{
    List<Categoria> findAll();

    List<Categoria> findByID(List<Long> idsCategorias);

    Categoria findByID(Long idCategoria);

    Categoria save(Categoria entidad);
    void delete(Long idCategoria);
}
