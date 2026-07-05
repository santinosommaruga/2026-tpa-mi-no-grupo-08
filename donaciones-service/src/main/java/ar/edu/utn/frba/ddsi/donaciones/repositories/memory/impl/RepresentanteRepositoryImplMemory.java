package ar.edu.utn.frba.ddsi.donaciones.repositories.memory.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.RepresentanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.memory.GenericMemoryRepository;
import org.springframework.stereotype.Repository;

@Repository
public class RepresentanteRepositoryImplMemory extends GenericMemoryRepository<Representante> implements RepresentanteRepository {
    @Override
    protected Long getID(Representante representante) {
        return representante.getId();
    }

    @Override
    protected void setID(Representante representante, Long id) {
        representante.setId(id);
    }
}
