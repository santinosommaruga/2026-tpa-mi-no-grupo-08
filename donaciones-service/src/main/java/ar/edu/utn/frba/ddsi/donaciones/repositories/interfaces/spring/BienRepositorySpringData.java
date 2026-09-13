package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BienRepositorySpringData extends JpaRepository<Bien, Long> {

    List<Bien> findByIdIn(List<Long> ids);

    List<Bien> findBySubcategoriaId(Long idSubcategoria);

    List<Bien> findByTipoBien(String tipoBien);
}
