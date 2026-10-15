package ar.edu.utn.frba.ddsi.repositories.spring;

import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MisionRepositorySpringData extends JpaRepository<Mision, Long> {

    @Query("SELECT m FROM Donante d JOIN d.categorias c JOIN c.misiones m " +
            "WHERE d.id = :idDonante AND m.estado = :estado ORDER BY m.fechaCompletada")
    List<Mision> findByDonanteAndEstado(@Param("idDonante") Long idDonante,
                                        @Param("estado") EstadoMision estado);
}
