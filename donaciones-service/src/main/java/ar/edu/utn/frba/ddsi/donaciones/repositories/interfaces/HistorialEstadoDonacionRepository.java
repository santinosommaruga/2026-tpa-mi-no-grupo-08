package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.HistorialEstadoDonacion;

import java.util.List;

public interface HistorialEstadoDonacionRepository{
    List<HistorialEstadoDonacion> findAll();
    List<HistorialEstadoDonacion> findByID(List<Long> ids);
    HistorialEstadoDonacion findByID(Long id);
    HistorialEstadoDonacion save(HistorialEstadoDonacion entidad);
    void delete(Long id);
}
