package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.GenericRepository;

public interface CategoriaRepository extends GenericRepository<Categoria> {
    Categoria findOrCreateByName(String nombre);
}
