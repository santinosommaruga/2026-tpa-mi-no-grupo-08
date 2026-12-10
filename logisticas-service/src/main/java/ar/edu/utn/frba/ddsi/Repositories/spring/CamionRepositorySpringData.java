package ar.edu.utn.frba.ddsi.Repositories.spring;

import ar.edu.utn.frba.ddsi.models.entities.Camion;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CamionRepositorySpringData extends MongoRepository<Camion, String> {

    Optional<Camion> findByPatenteIgnoreCase(String patente);

    Optional<Camion> findByIdChofer(Long idChofer);
}
