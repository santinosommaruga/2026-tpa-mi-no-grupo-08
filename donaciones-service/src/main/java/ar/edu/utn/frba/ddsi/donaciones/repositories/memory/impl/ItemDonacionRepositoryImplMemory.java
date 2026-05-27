package ar.edu.utn.frba.ddsi.donaciones.repositories.memory.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.ItemDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.memory.GenericMemoryRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ItemDonacionRepositoryImplMemory extends GenericMemoryRepository<ItemDonacion> implements ItemDonacionRepository {
    @Override
    protected Long getID(ItemDonacion itemDonacion) {
        return itemDonacion.getId();
    }

    @Override
    protected void setID(ItemDonacion itemDonacion, Long id) {
        itemDonacion.setId(id);
    }
}
