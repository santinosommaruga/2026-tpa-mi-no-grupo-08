package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.PropuestaAsignacion;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PropuestaAsignacionRepositorySpringData extends JpaRepository<PropuestaAsignacion, Long> {
    List<PropuestaAsignacion> findByIdIn(List<Long> ids);
    List<PropuestaAsignacion> findByDonacionId(Long idDonacion);
    List<PropuestaAsignacion> findByNecesidadId(Long idNecesidad);
    List<PropuestaAsignacion> findByVigenteTrue();
    List<PropuestaAsignacion> findByVigenteTrueAndDonacionIdIn(List<Long> idsDonaciones);
    Optional<PropuestaAsignacion> findByDonacionIdAndAsignadaTrue(Long idDonacion);

    // Puede haber más de una propuesta asignada por donación (varios algoritmos): se toma la más reciente
    Optional<PropuestaAsignacion> findFirstByDonacionIdAndAsignadaTrueOrderByIdDesc(Long idDonacion);
}
