package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Subcategoria;

import java.util.List;

public interface SubcategoriaRepository{
    List<Subcategoria> findAll();
    List<Subcategoria> findByID(List<Long> ids);
    Subcategoria findByID(Long id);
    Subcategoria save(Subcategoria entidad);
    void delete(Long id);
    Subcategoria findOrCreateByName(String nombre);
    Subcategoria findOrCreateByNameAndCategoria(String nombre, Categoria categoria);
}
