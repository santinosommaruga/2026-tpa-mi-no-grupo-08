package ar.edu.utn.frba.ddsi.donaciones.repositories.memory.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.memory.GenericMemoryRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@AllArgsConstructor
public class EntidadBeneficiariaRepositoryImplMemory extends GenericMemoryRepository<EntidadBeneficiaria> implements EntidadBeneficiariaRepository {
    @Override
    protected Long getID(EntidadBeneficiaria entidad) {
        return entidad.getId();
    }

    @Override
    protected void setID(EntidadBeneficiaria entidad, Long id) {
        entidad.setId(id);
    }
}
