package ar.edu.utn.frba.ddsi.donaciones.repositories.memory.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.memory.GenericMemoryRepository;
import org.springframework.stereotype.Repository;

@Repository
public class BienRepositoryImplMemory extends GenericMemoryRepository<Bien> implements BienRepository {
    @Override
    protected Long getID(Bien bien) {
        return bien.getId();
    }
    @Override
    protected void setID(Bien bien, Long id) {
        bien.setId(id);
    }
}
