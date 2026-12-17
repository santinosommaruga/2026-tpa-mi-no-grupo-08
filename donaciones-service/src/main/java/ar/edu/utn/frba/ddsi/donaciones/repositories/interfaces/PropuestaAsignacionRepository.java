package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.PropuestaAsignacion;
import java.util.List;

public interface PropuestaAsignacionRepository {
    List<PropuestaAsignacion> findAll();

    PropuestaAsignacion findById(Long idPropuesta);

    List<PropuestaAsignacion> findById(List<Long> idsPropuestas);

    List<PropuestaAsignacion> findByDonacion(Long idDonacion);

    List<PropuestaAsignacion> findByNecesidad(Long idNecesidad);

    List<PropuestaAsignacion> findByVigenteTrue();

    // Solo las vigentes de las donaciones indicadas (para armar una página del dashboard sin traer todas)
    List<PropuestaAsignacion> findVigentesByDonaciones(List<Long> idsDonaciones);

    PropuestaAsignacion save(PropuestaAsignacion propuesta);

    List<PropuestaAsignacion> saveAll(List<PropuestaAsignacion> propuestasAPersistir);

    void delete(Long idPropuesta);

    PropuestaAsignacion findByDonacionAsignada(Long idDonacionSegmentada);
}
