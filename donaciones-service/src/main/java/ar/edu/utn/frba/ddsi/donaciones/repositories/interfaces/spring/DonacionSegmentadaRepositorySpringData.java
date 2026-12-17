package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.TipoEstadoDonacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DonacionSegmentadaRepositorySpringData extends JpaRepository<DonacionSegmentada, Long> {

    @Query("SELECT DISTINCT d FROM DonacionSegmentada d " +
            "WHERE (:fechaInicio IS NULL OR d.fechaRegistro >= :fechaInicio) " +
            "AND (:fechaFin IS NULL OR d.fechaRegistro <= :fechaFin)")
    List<DonacionSegmentada> findAllByRangoFechas(@Param("fechaInicio") LocalDate fechaInicio,
                                                  @Param("fechaFin") LocalDate fechaFin);

    List<DonacionSegmentada> findByIdIn(List<Long> ids);

    // Corregido: JOIN d.itemsADonar i WHERE i.bien.id = :idBien
    @Query("SELECT DISTINCT d FROM DonacionSegmentada d JOIN d.itemsADonar i " +
            "WHERE i.bien.id = :idBien " +
            "AND (:fechaInicio IS NULL OR d.fechaRegistro >= :fechaInicio) " +
            "AND (:fechaFin IS NULL OR d.fechaRegistro <= :fechaFin)")
    List<DonacionSegmentada> findByBienIdAndRangoFechas(@Param("idBien") Long idBien,
                                                        @Param("fechaInicio") LocalDate fechaInicio,
                                                        @Param("fechaFin") LocalDate fechaFin);

    @Query("SELECT DISTINCT d FROM DonacionSegmentada d " +
            "WHERE d.donante.id = :idDonante " +
            "AND (:fechaInicio IS NULL OR d.fechaRegistro >= :fechaInicio) " +
            "AND (:fechaFin IS NULL OR d.fechaRegistro <= :fechaFin)")
    List<DonacionSegmentada> findByDonanteIdAndRangoFechas(@Param("idDonante") Long idDonante,
                                                           @Param("fechaInicio") LocalDate fechaInicio,
                                                           @Param("fechaFin") LocalDate fechaFin);

    @Query("SELECT DISTINCT d FROM DonacionSegmentada d " +
            "WHERE d.subcategoria.id = :idSubcategoria " +
            "AND (:fechaInicio IS NULL OR d.fechaRegistro >= :fechaInicio) " +
            "AND (:fechaFin IS NULL OR d.fechaRegistro <= :fechaFin)")
    List<DonacionSegmentada> findBySubcategoriaIdAndRangoFechas(@Param("idSubcategoria") Long idSubcategoria,
                                                                @Param("fechaInicio") LocalDate fechaInicio,
                                                                @Param("fechaFin") LocalDate fechaFin);

    List<DonacionSegmentada> findByDonacionId(Long idDonacion);

    @Query("SELECT DISTINCT d FROM DonacionSegmentada d " +
            "WHERE d.estadoActual = :estado " +
            "AND (:fechaInicio IS NULL OR d.fechaRegistro >= :fechaInicio) " +
            "AND (:fechaFin IS NULL OR d.fechaRegistro <= :fechaFin)")
    List<DonacionSegmentada> findByEstadoAndRangoFechas(@Param("estado") TipoEstadoDonacion estado,
                                                        @Param("fechaInicio") LocalDate fechaInicio,
                                                        @Param("fechaFin") LocalDate fechaFin);

    @Query("SELECT DISTINCT d FROM DonacionSegmentada d JOIN d.historialEntregas e " +
            "WHERE e.estado = :estado " +
            "AND (:fechaInicio IS NULL OR d.fechaRegistro >= :fechaInicio) " +
            "AND (:fechaFin IS NULL OR d.fechaRegistro <= :fechaFin)")
    List<DonacionSegmentada> findByEstadoEntregaAndRangoFechas(@Param("estado") TipoEstadoDonacion estado,
                                                               @Param("fechaInicio") LocalDate fechaInicio,
                                                               @Param("fechaFin") LocalDate fechaFin);

    // Donaciones en un estado, de la más antigua a la más nueva (las sin fecha al final), paginadas
    @Query("SELECT d FROM DonacionSegmentada d " +
        "WHERE d.estadoActual = :estado " +
        "ORDER BY CASE WHEN d.fechaRegistro IS NULL THEN 1 ELSE 0 END, d.fechaRegistro ASC, d.id ASC")
    List<DonacionSegmentada> findByEstadoOrdenadas(@Param("estado") TipoEstadoDonacion estado, Pageable pageable);

    long countByEstadoActual(TipoEstadoDonacion estado);

    // Carrusel de la landing: las entregadas con más cantidad. MySQL ordena y limita; solo viajan esas filas
    @Query("SELECT d FROM DonacionSegmentada d " +
            "WHERE d.estadoActual = :estado " +
            "AND (:fechaInicio IS NULL OR d.fechaRegistro >= :fechaInicio) " +
            "ORDER BY d.cantidad DESC, d.fechaRegistro DESC")
    List<DonacionSegmentada> findDestacadas(@Param("estado") TipoEstadoDonacion estado,
                                            @Param("fechaInicio") LocalDate fechaInicio,
                                            Pageable pageable);
}
