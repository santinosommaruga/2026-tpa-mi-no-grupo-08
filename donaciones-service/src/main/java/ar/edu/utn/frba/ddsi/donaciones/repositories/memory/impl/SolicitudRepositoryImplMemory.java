package ar.edu.utn.frba.ddsi.donaciones.repositories.memory.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.SolicitudNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.SolicitudRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.memory.GenericMemoryRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SolicitudRepositoryImplMemory extends GenericMemoryRepository<SolicitudNecesidad> implements SolicitudRepository {
    @Override
    protected Long getID(SolicitudNecesidad solicitud) {
        return solicitud.getId();
    }

    @Override
    protected void setID(SolicitudNecesidad solicitud, Long id) {
        solicitud.setId(id);
    }

    @Override
    public List<Long> findByIdEntidadBeneficiaria(Long idEntidadBeneficiaria) {
        return this.findAll().stream()
                .filter(solicitud -> idEntidadBeneficiaria.equals(solicitud.getIdEntidadSolicitante()))
                .map(this::getID)
                .toList();
    }
}
