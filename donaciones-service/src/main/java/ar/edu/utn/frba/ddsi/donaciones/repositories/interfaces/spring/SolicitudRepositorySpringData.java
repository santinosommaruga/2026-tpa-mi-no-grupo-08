package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.Solicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.TipoEstadoSolicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.TipoPlazoSolicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.TipoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SolicitudRepositorySpringData extends JpaRepository<Solicitud, Long> {

    List<Solicitud> findByIdIn(List<Long> ids);

    @Query("SELECT s FROM Solicitud s WHERE " +
            "(:fechaInicio IS NULL OR s.fechaRegistro >= :fechaInicio) AND " +
            "(:fechaFin IS NULL OR s.fechaRegistro <= :fechaFin)")
    List<Solicitud> findAllByRangoFechas(@Param("fechaInicio") LocalDate fechaInicio,
                                         @Param("fechaFin") LocalDate fechaFin);

    // Corregido: usa s.tipoEstadoSolicitud y el Enum TipoEstadoSolicitud
    @Query("SELECT s FROM Solicitud s WHERE s.tipoEstadoSolicitud = :estado AND " +
            "(:fechaInicio IS NULL OR s.fechaRegistro >= :fechaInicio) AND " +
            "(:fechaFin IS NULL OR s.fechaRegistro <= :fechaFin)")
    List<Solicitud> findByEstadoAndRangoFechas(@Param("estado") TipoEstadoSolicitud estado,
                                               @Param("fechaInicio") LocalDate fechaInicio,
                                               @Param("fechaFin") LocalDate fechaFin);

    // Corregido: usa s.tipoPlazoSolicitud y el Enum TipoPlazoSolicitud
    @Query("SELECT s FROM Solicitud s WHERE s.tipoPlazoSolicitud = :plazo AND " +
            "(:fechaInicio IS NULL OR s.fechaRegistro >= :fechaInicio) AND " +
            "(:fechaFin IS NULL OR s.fechaRegistro <= :fechaFin)")
    List<Solicitud> findByPlazoAndRangoFechas(@Param("plazo") TipoPlazoSolicitud plazo,
                                              @Param("fechaInicio") LocalDate fechaInicio,
                                              @Param("fechaFin") LocalDate fechaFin);

    // Corregido: usa s.tipoSolicitud y el Enum TipoSolicitud
    @Query("SELECT s FROM Solicitud s WHERE s.tipoSolicitud = :tipo AND " +
            "(:fechaInicio IS NULL OR s.fechaRegistro >= :fechaInicio) AND " +
            "(:fechaFin IS NULL OR s.fechaRegistro <= :fechaFin)")
    List<Solicitud> findByTipoAndRangoFechas(@Param("tipo") TipoSolicitud tipo,
                                             @Param("fechaInicio") LocalDate fechaInicio,
                                             @Param("fechaFin") LocalDate fechaFin);

    // Corregido: s.entidadSolicitante.id en lugar de s.entidadBeneficiaria.id
    @Query("SELECT s FROM Solicitud s WHERE s.entidadSolicitante.id = :idEntidadBeneficiaria AND " +
            "(:fechaInicio IS NULL OR s.fechaRegistro >= :fechaInicio) AND " +
            "(:fechaFin IS NULL OR s.fechaRegistro <= :fechaFin)")
    List<Solicitud> findByEntidadBeneficiariaIdAndRangoFechas(@Param("idEntidadBeneficiaria") Long idEntidadBeneficiaria,
                                                              @Param("fechaInicio") LocalDate fechaInicio,
                                                              @Param("fechaFin") LocalDate fechaFin);
}
