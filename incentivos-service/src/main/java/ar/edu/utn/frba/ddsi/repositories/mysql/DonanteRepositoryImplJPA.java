package ar.edu.utn.frba.ddsi.repositories.mysql;

import ar.edu.utn.frba.ddsi.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.repositories.spring.DonanteRepositorySpringData;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@AllArgsConstructor
public class DonanteRepositoryImplJPA implements DonanteRepository {

    private final DonanteRepositorySpringData springDataRepository;

    @Override
    public Donante buscarDonante(Long id) {
        return findById(id);
    }

    @Override
    public List<Donante> findAll() {
        return springDataRepository.findAll();
    }

    @Override
    public Donante findById(Long id) {
        return springDataRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el donante " + id));
    }

    @Override
    public boolean existsById(Long id) {
        return springDataRepository.existsById(id);
    }

    @Override
    public Donante save(Donante donante) {
        return springDataRepository.save(donante);
    }

    @Override
    public void delete(Donante donante) {
        springDataRepository.delete(donante);
    }
}
