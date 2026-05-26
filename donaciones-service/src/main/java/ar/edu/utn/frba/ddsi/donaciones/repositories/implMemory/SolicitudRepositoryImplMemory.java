package ar.edu.utn.frba.ddsi.donaciones.repositories.implMemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.SolicitudNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.SolicitudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class SolicitudRepositoryImplMemory implements SolicitudRepository {
    @Override
    public List<SolicitudNecesidad> findAll() {
        return List.of();
    }

    @Override
    public Optional<SolicitudNecesidad> findByID(Long id) {
        return Optional.empty();
    }

    @Override
    public SolicitudNecesidad save(SolicitudNecesidad necesidad) {
        return null;
    }

    @Override
    public void delete(SolicitudNecesidad necesidad) {

    }
}
