package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.TipoJuridico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DonanteRepositorySpringData extends JpaRepository<Donante, Long> {

    List<Donante> findByIdIn(List<Long> ids);

    @Query("SELECT d FROM Donante d WHERE " +
            "(:fechaInicio IS NULL OR d.fechaRegistro >= :fechaInicio) AND " +
            "(:fechaFin IS NULL OR d.fechaRegistro <= :fechaFin)")
    List<Donante> findAllByRangoFechas(@Param("fechaInicio") LocalDate fechaInicio,
                                       @Param("fechaFin") LocalDate fechaFin);

    @Query("SELECT d FROM Donante d WHERE d.tipoDonante = :tipo")
    List<Donante> findByTipoNombre(@Param("tipo") TipoDonante tipo);

    @Query("SELECT d FROM Donante d WHERE d.tipoJuridico = :tipoJuridico")
    List<Donante> findByTipoJuridicoNombre(@Param("tipoJuridico") TipoJuridico tipoJuridico);

    // FETCH ansioso de la colección 'contactos' para evitar LazyInitializationException en hilos asincrónicos
    @Query("SELECT DISTINCT d FROM Donante d LEFT JOIN FETCH d.contactos WHERE d.documentoOCuil = :doc")
    Optional<Donante> findByDocumentoOCuilWithContactos(@Param("doc") Long doc);

    // Búsqueda por palabras del nombre usando el índice FULLTEXT; el Pageable limita la cantidad
    @Query(value = "SELECT * FROM donante " +
            "WHERE MATCH(nombre_o_razon_social) AGAINST (:palabras IN BOOLEAN MODE) " +
            "ORDER BY nombre_o_razon_social",
            nativeQuery = true)
    List<Donante> buscarPorPalabras(@Param("palabras") String palabras, Pageable pageable);

    // Contención en el número: "2834" encuentra 20283456789. LIKE '%x%' no usa índice,
    // pero sobre unas decenas de miles de filas es un recorrido de pocos milisegundos
    @Query(value = "SELECT * FROM donante " +
            "WHERE CAST(documento_o_cuil AS CHAR) LIKE CONCAT('%', :digitos, '%') " +
            "ORDER BY nombre_o_razon_social",
            nativeQuery = true)
    List<Donante> buscarPorDocumento(@Param("digitos") String digitos, Pageable pageable);
}