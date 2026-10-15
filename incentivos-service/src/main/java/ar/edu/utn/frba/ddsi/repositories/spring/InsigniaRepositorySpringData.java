package ar.edu.utn.frba.ddsi.repositories.spring;

import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InsigniaRepositorySpringData extends JpaRepository<Insignia, Long> {

    Optional<Insignia> findByNombre(String nombre);

    @Query("SELECT i FROM Donante d JOIN d.categorias c JOIN c.misiones m JOIN m.insignia i " +
            "WHERE d.id = :idDonante AND m.estado = :estado")
    List<Insignia> findByDonanteAndEstadoMision(@Param("idDonante") Long idDonante,
                                                @Param("estado") EstadoMision estado);
}
