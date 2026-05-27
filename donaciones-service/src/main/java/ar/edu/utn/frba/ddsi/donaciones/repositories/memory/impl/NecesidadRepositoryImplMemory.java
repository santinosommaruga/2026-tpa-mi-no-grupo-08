package ar.edu.utn.frba.ddsi.donaciones.repositories.memory.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.ItemNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.memory.GenericMemoryRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@AllArgsConstructor
public class NecesidadRepositoryImplMemory extends GenericMemoryRepository<ItemNecesidad> implements NecesidadRepository {
    @Override
    protected Long getID(ItemNecesidad itemNecesidad) {
        return itemNecesidad.getId();
    }

    @Override
    protected void setID(ItemNecesidad itemNecesidad, Long id) {
        itemNecesidad.setId(id);
    }
}
