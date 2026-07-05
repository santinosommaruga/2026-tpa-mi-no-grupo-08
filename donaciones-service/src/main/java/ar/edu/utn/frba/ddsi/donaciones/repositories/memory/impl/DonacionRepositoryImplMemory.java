package ar.edu.utn.frba.ddsi.donaciones.repositories.memory.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.memory.GenericMemoryRepository;
import org.springframework.stereotype.Repository;

@Repository
public class DonacionRepositoryImplMemory extends GenericMemoryRepository<Donacion> implements DonacionRepository {

    @Override
    protected Long getID(Donacion donacion) {
        return donacion.getId();
    }
    @Override
    protected void setID(Donacion donacion, Long id) {
        donacion.setId(id);
    }
}
