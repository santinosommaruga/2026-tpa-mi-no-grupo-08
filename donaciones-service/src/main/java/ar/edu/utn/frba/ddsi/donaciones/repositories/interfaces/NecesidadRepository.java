package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;

import java.util.List;

public interface NecesidadRepository{
    List<Necesidad> findAll();
    List<Necesidad> findByID(List<Long> ids);
    Necesidad findByID(Long id);
    Necesidad save(Necesidad entidad);
    void delete(Long id);
    void deleteBySolicitudId(Long idSolicitud);
    List<Necesidad> findBySolicitudId(Long id);
    List<Necesidad> findNecesidadesActivas();
}
