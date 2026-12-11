package ar.edu.utn.frba.ddsi.Repositories.spring;

import ar.edu.utn.frba.ddsi.models.entities.Planificacion.SolicitudPlanificacion;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface SolicitudPlanificacionRepositorySpringData extends MongoRepository<SolicitudPlanificacion, String> {
    List<SolicitudPlanificacion> findByEstado(String estado);
}
