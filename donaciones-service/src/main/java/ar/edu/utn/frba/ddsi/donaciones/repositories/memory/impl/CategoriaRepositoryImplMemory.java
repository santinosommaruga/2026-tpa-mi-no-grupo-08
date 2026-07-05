package ar.edu.utn.frba.ddsi.donaciones.repositories.memory.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.CategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.memory.GenericMemoryRepository;
import org.springframework.stereotype.Repository;

@Repository
public class CategoriaRepositoryImplMemory extends GenericMemoryRepository<Categoria> implements CategoriaRepository {
    @Override
    protected Long getID(Categoria categoria) {
        return categoria.getId();
    }

    @Override
    protected void setID(Categoria categoria, Long id) {
        categoria.setId(id);
    }
}
