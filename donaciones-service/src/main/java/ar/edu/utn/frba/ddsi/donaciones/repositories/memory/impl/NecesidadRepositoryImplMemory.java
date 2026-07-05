package ar.edu.utn.frba.ddsi.donaciones.repositories.memory.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.ItemNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.memory.GenericMemoryRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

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
    @Override
    public void deleteBySolicitudId(Long idSolicitud) {
        List<Long> idsAEliminar = this.findAll().stream()
                .filter(item -> idSolicitud.equals(item.getIdSolicitud()))
                .map(this::getID)
                .toList();
        idsAEliminar.forEach(this::delete);
    }
    @Override
    public List<ItemNecesidad> findBySolicitudId(Long id) {
        return this.findAll().stream().filter(item -> id.equals(item.getIdSolicitud())).toList();
    }
}
