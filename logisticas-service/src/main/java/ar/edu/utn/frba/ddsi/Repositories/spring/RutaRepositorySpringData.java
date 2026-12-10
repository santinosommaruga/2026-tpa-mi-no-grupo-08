package ar.edu.utn.frba.ddsi.Repositories.spring;

import ar.edu.utn.frba.ddsi.models.entities.Ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;

@Repository
public interface RutaRepositorySpringData extends MongoRepository<Ruta, String> {

    Optional<Ruta> findFirstByPatenteCamionAndEstadoOrderByFechaDesc(String patenteCamion, EstadoRuta estado);

    Optional<Ruta> findFirstByPatenteCamionAndEstadoOrderByFechaAsc(String patenteCamion, EstadoRuta estado);

    boolean existsByIdPlanificacionAndIdRutaExterna(String idPlanificacion, String idRutaExterna);

    boolean existsByPatenteCamionIgnoreCaseAndEstadoIn(String patenteCamion, Collection<EstadoRuta> estados);
}
