package ar.edu.utn.frba.ddsi.donaciones.repositories.memory.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.memory.GenericMemoryRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class SubcategoriaRepositoryImplMemory extends GenericMemoryRepository<Subcategoria> implements SubcategoriaRepository {

    @Override
    protected Long getID(Subcategoria subcategoria) {
        return subcategoria.getId();
    }

    @Override
    protected void setID(Subcategoria subcategoria, Long id) {
        subcategoria.setId(id);
    }
}