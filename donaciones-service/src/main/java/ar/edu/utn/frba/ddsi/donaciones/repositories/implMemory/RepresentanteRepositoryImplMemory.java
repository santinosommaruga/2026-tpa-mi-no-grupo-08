package ar.edu.utn.frba.ddsi.donaciones.repositories.implMemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;
import ar.edu.utn.frba.ddsi.donaciones.repositories.RepresentanteRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class RepresentanteRepositoryImplMemory implements RepresentanteRepository {
    @Override
    public Optional<Representante> findByID(Long id) {
        return Optional.empty();
    }
}
