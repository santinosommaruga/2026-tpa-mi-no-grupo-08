package ar.edu.utn.frba.ddsi.donaciones.repositories.memory.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.itemDonacion.HistorialEstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.HistorialEstadoDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.memory.GenericMemoryRepository;

public class HistorialEstadoDonacionRepositoryImplMemory extends GenericMemoryRepository<HistorialEstadoDonacion> implements HistorialEstadoDonacionRepository {
    @Override
    protected Long getID(HistorialEstadoDonacion historialEstadoDonacion) {
        return historialEstadoDonacion.getId();
    }
    @Override
    protected void setID(HistorialEstadoDonacion historialEstadoDonacion, Long id) {
        historialEstadoDonacion.setId(id);
    }
}
