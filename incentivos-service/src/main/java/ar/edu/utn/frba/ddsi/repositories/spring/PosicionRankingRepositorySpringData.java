package ar.edu.utn.frba.ddsi.repositories.spring;

import ar.edu.utn.frba.ddsi.models.entities.Ranking.PosicionRanking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PosicionRankingRepositorySpringData extends JpaRepository<PosicionRanking, Long> {

    @Query("SELECT p FROM PosicionRanking p JOIN FETCH p.donante WHERE p.mes = :mes ORDER BY p.posicion")
    List<PosicionRanking> findByMesOrdenado(@Param("mes") String mes);

    // DELETE en bloque: se ejecuta en el momento, antes de insertar el ranking nuevo
    // (con deleteBy derivado Hibernate inserta antes de borrar y choca con la unique)
    @Modifying
    @Query("DELETE FROM PosicionRanking p WHERE p.mes = :mes")
    void borrarPorMes(@Param("mes") String mes);
}
