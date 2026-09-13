package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.TipoEstadoDonacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DonacionSegmentadaRepositorySpringData extends JpaRepository<DonacionSegmentada, Long> {

    List<DonacionSegmentada> findByIdIn(List<Long> ids);

    @Query("SELECT ds FROM DonacionSegmentada ds WHERE " +
            "(:fechaInicio IS NULL OR ds.fechaRegistro >= :fechaInicio) AND " +
            "(:fechaFin IS NULL OR ds.fechaRegistro <= :fechaFin)")
    List<DonacionSegmentada> findAllByRangoFechas(@Param("fechaInicio") LocalDate fechaInicio,
                                                  @Param("fechaFin") LocalDate fechaFin);

    @Query("SELECT ds FROM DonacionSegmentada ds WHERE ds.donacion.donante.id = :idDonante AND " +
            "(:fechaInicio IS NULL OR ds.fechaRegistro >= :fechaInicio) AND " +
            "(:fechaFin IS NULL OR ds.fechaRegistro <= :fechaFin)")
    List<DonacionSegmentada> findByDonanteIdAndRangoFechas(@Param("idDonante") Long idDonante,
                                                           @Param("fechaInicio") LocalDate fechaInicio,
                                                           @Param("fechaFin") LocalDate fechaFin);

    @Query("SELECT ds FROM DonacionSegmentada ds WHERE ds.bien.subcategoria.id = :idSubcategoria AND " +
            "(:fechaInicio IS NULL OR ds.fechaRegistro >= :fechaInicio) AND " +
            "(:fechaFin IS NULL OR ds.fechaRegistro <= :fechaFin)")
    List<DonacionSegmentada> findBySubcategoriaIdAndRangoFechas(@Param("idSubcategoria") Long idSubcategoria,
                                                                @Param("fechaInicio") LocalDate fechaInicio,
                                                                @Param("fechaFin") LocalDate fechaFin);

    List<DonacionSegmentada> findByDonacionId(Long idDonacion);

    @Query("SELECT ds FROM DonacionSegmentada ds WHERE ds.bien.id = :idBien AND " +
            "(:fechaInicio IS NULL OR ds.fechaRegistro >= :fechaInicio) AND " +
            "(:fechaFin IS NULL OR ds.fechaRegistro <= :fechaFin)")
    List<DonacionSegmentada> findByBienIdAndRangoFechas(@Param("idBien") Long idBien,
                                                        @Param("fechaInicio") LocalDate fechaInicio,
                                                        @Param("fechaFin") LocalDate fechaFin);

    @Query("SELECT ds FROM DonacionSegmentada ds WHERE ds.estadoActual = :estado AND " +
            "(:fechaInicio IS NULL OR ds.fechaRegistro >= :fechaInicio) AND " +
            "(:fechaFin IS NULL OR ds.fechaRegistro <= :fechaFin)")
    List<DonacionSegmentada> findByEstadoAndRangoFechas(@Param("estado") TipoEstadoDonacion estado,
                                                        @Param("fechaInicio") LocalDate fechaInicio,
                                                        @Param("fechaFin") LocalDate fechaFin);

    // 2. Corregido haciendo JOIN a historialEntregas y filtrando por he.estado
    @Query("SELECT DISTINCT ds FROM DonacionSegmentada ds " +
            "JOIN ds.historialEntregas he " +
            "WHERE he.estado = :estado AND " +
            "(:fechaInicio IS NULL OR ds.fechaRegistro >= :fechaInicio) AND " +
            "(:fechaFin IS NULL OR ds.fechaRegistro <= :fechaFin)")
    List<DonacionSegmentada> findByEstadoEntregaAndRangoFechas(@Param("estado") TipoEstadoDonacion estado,
                                                               @Param("fechaInicio") LocalDate fechaInicio,
                                                               @Param("fechaFin") LocalDate fechaFin);
}