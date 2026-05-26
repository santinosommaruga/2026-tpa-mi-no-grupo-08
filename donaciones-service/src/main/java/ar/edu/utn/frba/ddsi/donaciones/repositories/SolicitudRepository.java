package ar.edu.utn.frba.ddsi.donaciones.repositories;


import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.SolicitudNecesidad;

import java.util.List;
import java.util.Optional;

public interface SolicitudRepository {
    List<SolicitudNecesidad> findAll();
    Optional<SolicitudNecesidad> findByID(Long id);
    SolicitudNecesidad save(SolicitudNecesidad necesidad);
    void delete(SolicitudNecesidad necesidad);
}