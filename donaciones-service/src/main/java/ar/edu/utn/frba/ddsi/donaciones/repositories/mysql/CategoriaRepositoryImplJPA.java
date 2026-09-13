package ar.edu.utn.frba.ddsi.donaciones.repositories.mysql;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.CategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring.CategoriaRepositorySpringData;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile({"dev", "default"})
@AllArgsConstructor
public class CategoriaRepositoryImplJPA implements CategoriaRepository {

    private final CategoriaRepositorySpringData springDataRepository;

    @Override
    public List<Categoria> findAll() {
        return springDataRepository.findAll();
    }

    @Override
    public List<Categoria> findByID(List<Long> idsCategorias) {
        return springDataRepository.findByIdIn(idsCategorias);
    }

    @Override
    public Categoria findByID(Long idCategoria) {
        return springDataRepository.findById(idCategoria).orElse(null);
    }

    @Override
    public Categoria save(Categoria entidad) {
        return springDataRepository.save(entidad);
    }

    @Override
    public void delete(Long idCategoria) {
        springDataRepository.deleteById(idCategoria);
    }
}
