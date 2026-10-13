package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DonacionRepositorySpringData extends JpaRepository<Donacion, Long> {

    @Query("SELECT DISTINCT d FROM Donacion d " +
            "WHERE (:fechaInicio IS NULL OR d.fechaRegistro >= :fechaInicio) " +
            "AND (:fechaFin IS NULL OR d.fechaRegistro <= :fechaFin)")
    List<Donacion> findAllByRangoFechas(@Param("fechaInicio") LocalDate fechaInicio,
                                        @Param("fechaFin") LocalDate fechaFin);

    List<Donacion> findByIdIn(List<Long> ids);

    // Corregido: JOIN d.itemsADonar i WHERE i.bien.id = :idBien (en lugar de d.bienes)
    @Query("SELECT DISTINCT d FROM Donacion d JOIN d.itemsADonar i " +
            "WHERE i.bien.id = :idBien " +
            "AND (:fechaInicio IS NULL OR d.fechaRegistro >= :fechaInicio) " +
            "AND (:fechaFin IS NULL OR d.fechaRegistro <= :fechaFin)")
    List<Donacion> findByBienIdAndRangoFechas(@Param("idBien") Long idBien,
                                              @Param("fechaInicio") LocalDate fechaInicio,
                                              @Param("fechaFin") LocalDate fechaFin);

    @Query("SELECT DISTINCT d FROM Donacion d " +
            "WHERE d.donante.id = :idDonante " +
            "AND (:fechaInicio IS NULL OR d.fechaRegistro >= :fechaInicio) " +
            "AND (:fechaFin IS NULL OR d.fechaRegistro <= :fechaFin)")
    List<Donacion> findByDonanteIdAndRangoFechas(@Param("idDonante") Long idDonante,
                                                 @Param("fechaInicio") LocalDate fechaInicio,
                                                 @Param("fechaFin") LocalDate fechaFin);
}
