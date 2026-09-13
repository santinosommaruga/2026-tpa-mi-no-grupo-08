package ar.edu.utn.frba.ddsi.donaciones.repositories.mysql;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring.SubcategoriaRepositorySpringData;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile({"dev", "default"})
@AllArgsConstructor
public class SubcategoriaRepositoryImplJPA implements SubcategoriaRepository {

    private final SubcategoriaRepositorySpringData springDataRepository;

    @Override
    public List<Subcategoria> findAll() {
        return springDataRepository.findAll();
    }

    @Override
    public Subcategoria findByID(Long idSubcategoria) {
        return springDataRepository.findById(idSubcategoria).orElse(null);
    }

    @Override
    public List<Subcategoria> findByID(List<Long> idsSubcategorias) {
        if (idsSubcategorias == null || idsSubcategorias.isEmpty()) return List.of();
        return springDataRepository.findByIdIn(idsSubcategorias);
    }

    @Override
    public List<Subcategoria> findByCategoria(Long idCategoria) {
        return springDataRepository.findByCategoriaId(idCategoria);
    }

    @Override
    public Subcategoria save(Subcategoria entidad) {
        return springDataRepository.save(entidad);
    }

    @Override
    public void delete(Long idSubcategoria) {
        springDataRepository.deleteById(idSubcategoria);
    }
}
