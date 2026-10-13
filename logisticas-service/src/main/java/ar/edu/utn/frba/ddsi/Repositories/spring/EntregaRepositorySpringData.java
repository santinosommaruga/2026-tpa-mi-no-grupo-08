package ar.edu.utn.frba.ddsi.Repositories.spring;

import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EntregaRepositorySpringData extends MongoRepository<Entrega, String> {

    Optional<Entrega> findByCodigoIgnoreCase(String codigo);
}
