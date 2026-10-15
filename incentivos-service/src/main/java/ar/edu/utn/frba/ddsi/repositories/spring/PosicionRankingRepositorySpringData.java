package ar.edu.utn.frba.ddsi.repositories.spring;

import ar.edu.utn.frba.ddsi.models.entities.Ranking.PosicionRanking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Repository
public interface PosicionRankingRepositorySpringData extends JpaRepository<PosicionRanking, Long> {

    List<PosicionRanking> findByMesOrderByPosicion(YearMonth mes);

    Optional<PosicionRanking> findByMesAndDonanteId(YearMonth mes, Long idDonante);

    @Query("SELECT DISTINCT p.mes FROM PosicionRanking p ORDER BY p.mes DESC")
    List<YearMonth> mesesConRanking();

    // DELETE en bloque: se ejecuta en el momento, antes de insertar el ranking nuevo
    // (con deleteBy derivado Hibernate inserta antes de borrar y choca con la unique)
    @Modifying
    @Query("DELETE FROM PosicionRanking p WHERE p.mes = :mes")
    void borrarPorMes(@Param("mes") YearMonth mes);
}
