package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RepresentanteRepositorySpringData extends JpaRepository<Representante, Long> {

    List<Representante> findByIdIn(List<Long> ids);

    @Query("SELECT r FROM EntidadBeneficiaria eb JOIN eb.representantes r WHERE eb.id = :idEntidad")
    List<Representante> findByEntidadBeneficiariaId(@Param("idEntidad") Long idEntidad);

    @Query("SELECT r FROM Donante d JOIN d.representantes r WHERE d.id = :idDonante")
    List<Representante> findByDonanteId(@Param("idDonante") Long idDonante);
}
