package ar.edu.utn.frba.ddsi.repositories.mysql;

import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.repositories.InsigniaRepository;
import ar.edu.utn.frba.ddsi.repositories.spring.InsigniaRepositorySpringData;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@AllArgsConstructor
public class InsigniaRepositoryImplJPA implements InsigniaRepository {

    private final InsigniaRepositorySpringData springDataRepository;

    // id: id del donante
    @Override
    public List<Insignia> buscarInsigniasObtenidas(Long id) {
        return springDataRepository.findByDonanteAndEstadoMision(id, EstadoMision.COMPLETADA);
    }

    @Override
    public List<Insignia> findAll() {
        return springDataRepository.findAll();
    }

    @Override
    public Optional<Insignia> findById(Long id) {
        return springDataRepository.findById(id);
    }

    @Override
    public Optional<Insignia> findByNombre(String nombre) {
        return springDataRepository.findByNombre(nombre);
    }

    @Override
    public Insignia save(Insignia insignia) {
        return springDataRepository.save(insignia);
    }

    @Override
    public void delete(Insignia insignia) {
        springDataRepository.delete(insignia);
    }
}
