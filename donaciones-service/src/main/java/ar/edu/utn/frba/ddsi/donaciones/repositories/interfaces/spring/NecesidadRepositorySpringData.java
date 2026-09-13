package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface NecesidadRepositorySpringData extends JpaRepository<Necesidad, Long> {

    List<Necesidad> findByIdIn(List<Long> ids);

    @Query("SELECT n FROM Necesidad n WHERE " +
            "(:fechaInicio IS NULL OR n.fechaRegistro >= :fechaInicio) AND " +
            "(:fechaFin IS NULL OR n.fechaRegistro <= :fechaFin)")
    List<Necesidad> findAllByRangoFechas(@Param("fechaInicio") LocalDate fechaInicio,
                                         @Param("fechaFin") LocalDate fechaFin);

    List<Necesidad> findBySolicitudId(Long idSolicitud);

    @Query("SELECT n FROM Necesidad n WHERE n.tipoEstadoNecesidad = :estado AND " +
            "(:fechaInicio IS NULL OR n.fechaRegistro >= :fechaInicio) AND " +
            "(:fechaFin IS NULL OR n.fechaRegistro <= :fechaFin)")
    List<Necesidad> findByEstadoAndRangoFechas(@Param("estado") String estado,
                                               @Param("fechaInicio") LocalDate fechaInicio,
                                               @Param("fechaFin") LocalDate fechaFin);

    @Query("SELECT n FROM Necesidad n WHERE n.subcategoria.id = :idSubcategoria AND " +
            "(:fechaInicio IS NULL OR n.fechaRegistro >= :fechaInicio) AND " +
            "(:fechaFin IS NULL OR n.fechaRegistro <= :fechaFin)")
    List<Necesidad> findBySubcategoriaIdAndRangoFechas(@Param("idSubcategoria") Long idSubcategoria,
                                                       @Param("fechaInicio") LocalDate fechaInicio,
                                                       @Param("fechaFin") LocalDate fechaFin);

    // TODO: No se si esta bien esta query
    @Query("SELECT n FROM Necesidad n WHERE n.tipoEstadoNecesidad <> 'ENTREGADA' AND n.tipoEstadoNecesidad <> 'CANCELADA'")
    List<Necesidad> findNecesidadesActivas();
}
