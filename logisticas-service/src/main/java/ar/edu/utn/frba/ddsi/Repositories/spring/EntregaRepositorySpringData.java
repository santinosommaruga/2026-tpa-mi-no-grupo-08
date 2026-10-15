package ar.edu.utn.frba.ddsi.Repositories.spring;

import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.EstadoEntrega;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EntregaRepositorySpringData extends MongoRepository<Entrega, String> {

    Optional<Entrega> findByCodigoIgnoreCase(String codigo);

    List<Entrega> findByRutaId(String rutaId);

    List<Entrega> findByEstadoEntregaAndRutaIdIsNull(EstadoEntrega estado);

    boolean existsByDonacionId(Long idDonacion);
}
