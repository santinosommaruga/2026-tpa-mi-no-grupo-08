package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Unidad;

import java.util.List;

public interface SubcategoriaRepository{
    Subcategoria create(String nombre, Categoria categoria, Unidad unidad);
    Subcategoria update(Long id, String nombre, Categoria categoria, Unidad unidad);
    List<Subcategoria> findAll();
    List<Subcategoria> findByID(List<Long> ids);
    Subcategoria findByID(Long id);
    Subcategoria findByName(String nombre);
    Subcategoria save(Subcategoria entidad);
    void delete(Long id);
}
