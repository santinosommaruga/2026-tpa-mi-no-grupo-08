package ar.edu.utn.frba.ddsi.repositories.spring;

import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoriaRepositorySpringData extends JpaRepository<Categoria, Long> {

    @Query("SELECT m FROM Categoria c JOIN c.misiones m WHERE c.id = :idCategoria AND m.estado = :estado")
    List<Mision> findMisionesByCategoriaAndEstado(@Param("idCategoria") Long idCategoria,
                                                  @Param("estado") EstadoMision estado);
}
