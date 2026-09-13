package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubcategoriaRepositorySpringData extends JpaRepository<Subcategoria, Long> {

    List<Subcategoria> findByIdIn(List<Long> idsSubcategorias);

    List<Subcategoria> findByCategoriaId(Long idCategoria);
}
