package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.GenericRepository;

public interface SubcategoriaRepository extends GenericRepository<Subcategoria> {
    Subcategoria findOrCreateByName(String nombre);
    Subcategoria findOrCreateByNameAndCategoria(String nombre, Categoria categoria);
}
