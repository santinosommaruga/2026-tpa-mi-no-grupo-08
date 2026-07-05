package ar.edu.utn.frba.ddsi.donaciones.repositories.memory.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.itemDonacion.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.ItemDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.memory.GenericMemoryRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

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

    @Override
    public void deleteByDonacionId(Long idDonacion) {
        List<Long> idsAEliminar = this.findAll().stream()
                .filter(item -> idDonacion.equals(item.getIdDonacion()))
                .map(this::getID)
                .toList();
        idsAEliminar.forEach(this::delete);
    }
}
