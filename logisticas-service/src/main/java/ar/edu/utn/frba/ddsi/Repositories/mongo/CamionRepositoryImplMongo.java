package ar.edu.utn.frba.ddsi.Repositories.mongo;

import ar.edu.utn.frba.ddsi.Exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.Repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.Repositories.spring.CamionRepositorySpringData;
import ar.edu.utn.frba.ddsi.models.entities.Camion;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@AllArgsConstructor
public class CamionRepositoryImplMongo implements CamionRepository {

    private final CamionRepositorySpringData springDataRepository;

    @Override
    public Camion findById(String id) {
        return springDataRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el repositorio"));
    }

    @Override
    public Camion findByPatente(String patente) {
        return springDataRepository.findByPatenteIgnoreCase(patente).orElse(null);
    }

    @Override
    public Camion findByIdChofer(Long idChofer) {
        return springDataRepository.findByIdChofer(idChofer).orElse(null);
    }

    @Override
    public List<Camion> findAll() {
        return springDataRepository.findAll();
    }

    @Override
    public Camion save(Camion camion) {
        return springDataRepository.save(camion);
    }

    @Override
    public void delete(String id) {
        springDataRepository.deleteById(id);
    }
}
