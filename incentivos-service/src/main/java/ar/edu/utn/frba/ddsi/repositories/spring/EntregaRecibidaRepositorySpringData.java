package ar.edu.utn.frba.ddsi.repositories.spring;

import ar.edu.utn.frba.ddsi.models.entities.Entrega.EntregaRecibida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EntregaRecibidaRepositorySpringData extends JpaRepository<EntregaRecibida, Long> {
    List<EntregaRecibida> findByIdDonante(Long idDonante);

    @Query("SELECT COUNT(DISTINCT e.idEntidadBeneficiaria) FROM EntregaRecibida e " +
            "WHERE e.idDonante = :idDonante AND e.idEntidadBeneficiaria IS NOT NULL")
    long contarOrganizacionesAsistidas(@Param("idDonante") Long idDonante);
}
