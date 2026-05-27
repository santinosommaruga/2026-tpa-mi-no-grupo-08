package ar.edu.utn.frba.ddsi.donaciones.repositories.memory.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.RepresentanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.memory.GenericMemoryRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
