package ar.edu.utn.frba.ddsi.repositories.mysql;

import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.repositories.spring.CategoriaRepositorySpringData;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@AllArgsConstructor
public class CategoriaRepositoryImplJPA implements CategoriaRepository {

    private final CategoriaRepositorySpringData springDataRepository;

    @Override
    public List<Mision> buscarMisionesDeCategoriaCompletadas(Long id) {
        return springDataRepository.findMisionesByCategoriaAndEstado(id, EstadoMision.COMPLETADA);
    }

    @Override
    public List<Categoria> findAll() {
        return springDataRepository.findAll();
    }

    @Override
    public Optional<Categoria> findById(Long id) {
        return springDataRepository.findById(id);
    }

    @Override
    public Categoria save(Categoria categoria) {
        return springDataRepository.save(categoria);
    }

    @Override
    public void delete(Categoria categoria) {
        springDataRepository.delete(categoria);
    }
}
