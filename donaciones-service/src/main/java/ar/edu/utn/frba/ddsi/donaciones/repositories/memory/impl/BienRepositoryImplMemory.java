package ar.edu.utn.frba.ddsi.donaciones.repositories.memory.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.memory.GenericMemoryRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
