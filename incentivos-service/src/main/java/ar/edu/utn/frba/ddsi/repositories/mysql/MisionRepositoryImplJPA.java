package ar.edu.utn.frba.ddsi.repositories.mysql;

import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.repositories.MisionRepository;
import ar.edu.utn.frba.ddsi.repositories.spring.MisionRepositorySpringData;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@AllArgsConstructor
public class MisionRepositoryImplJPA implements MisionRepository {

    private final MisionRepositorySpringData springDataRepository;

    // id: id del donante
    @Override
    public List<Mision> buscarMisionesCompletadas(Long id) {
        return springDataRepository.findByDonanteAndEstado(id, EstadoMision.COMPLETADA);
    }

    @Override
    public List<Mision> findAll() {
        return springDataRepository.findAll();
    }

    @Override
    public Optional<Mision> findById(Long id) {
        return springDataRepository.findById(id);
    }

    @Override
    public Mision save(Mision mision) {
        return springDataRepository.save(mision);
    }

    @Override
    public void delete(Mision mision) {
        springDataRepository.delete(mision);
    }
}
