package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.ItemNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.GenericRepository;

import java.util.List;

public interface NecesidadRepository extends GenericRepository<ItemNecesidad> {
    void deleteBySolicitudId(Long idSolicitud);
    List<ItemNecesidad> findBySolicitudId(Long id);
}
