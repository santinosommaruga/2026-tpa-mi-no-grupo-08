package ar.edu.utn.frba.ddsi.donaciones.repositories.implMemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;
import ar.edu.utn.frba.ddsi.donaciones.repositories.BienRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class BienRepositoryImplMemory implements BienRepository {
    @Override
    public List<Bien> findAll() {
        return List.of();
    }

    @Override
    public Optional<Bien> findByID(Long id) {
        return Optional.empty();
    }

    @Override
    public Bien save(Bien necesidad) {
        return null;
    }

    @Override
    public void delete(Bien necesidad) {

    }
}
