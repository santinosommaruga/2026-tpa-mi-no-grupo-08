package ar.edu.utn.frba.ddsi.donaciones.repositories.memory.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.ItemNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.memory.GenericMemoryRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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
