package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.PropuestaAsignacion;
import java.util.List;

public interface PropuestaAsignacionRepository {
    List<PropuestaAsignacion> findAll();

    PropuestaAsignacion findByID(Long idPropuesta);

    List<PropuestaAsignacion> findByID(List<Long> idsPropuestas);

    List<PropuestaAsignacion> findByDonacion(Long idDonacion);

    List<PropuestaAsignacion> findByNecesidad(Long idNecesidad);

    PropuestaAsignacion save(PropuestaAsignacion propuesta);

    List<PropuestaAsignacion> saveAll(List<PropuestaAsignacion> propuestasAPersistir);

    void delete(Long idPropuesta);

    default PropuestaAsignacion findById(Long idPropuesta) {
        return findByID(idPropuesta);
    }

    PropuestaAsignacion findByDonacionAsignada(Long idDonacionSegmentada);

}
