package ar.edu.utn.frba.ddsi.donaciones.repositories.mysql;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.TipoEstadoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad.EstadoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring.NecesidadRepositorySpringData;
import jakarta.persistence.EntityManager;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
@Profile({"dev", "default"})
@AllArgsConstructor
public class NecesidadRepositoryImplJPA implements NecesidadRepository {

    private final NecesidadRepositorySpringData springDataRepository;
    private final EntityManager entityManager;

    @Override
    public List<Necesidad> findAll(LocalDate fechaInicio, LocalDate fechaFin) {
        return springDataRepository.findAllByRangoFechas(fechaInicio, fechaFin);
    }

    @Override
    public List<Necesidad> findByID(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        return springDataRepository.findByIdIn(ids);
    }

    @Override
    public Necesidad findByID(Long idNecesidad) {
        return springDataRepository.findById(idNecesidad).orElse(null);
    }

    @Override
    public List<Necesidad> findBySolicitud(Long idSolicitud) {
        return springDataRepository.findBySolicitudId(idSolicitud);
    }

    @Override
    public List<Necesidad> findByEstado(String estado, LocalDate fechaInicio, LocalDate fechaFin) {
        return springDataRepository.findByEstadoAndRangoFechas(estado, fechaInicio, fechaFin);
    }

    @Override
    public List<Necesidad> findBySubcategoria(Long idSubcategoria, LocalDate fechaInicio, LocalDate fechaFin) {
        return springDataRepository.findBySubcategoriaIdAndRangoFechas(idSubcategoria, fechaInicio, fechaFin);
    }

    @Override
    public List<Necesidad> findNecesidadesActivas() {
        return springDataRepository.findByTipoEstadoNecesidadIn(List.of(
                TipoEstadoNecesidad.NO_CUBIERTA,
                TipoEstadoNecesidad.PARCIALMENTE_CUBIERTA
        ));
    }

    @Override
    public EstadoNecesidad actualizarEstado(EstadoNecesidad estadoNecesidad) {
        return entityManager.merge(estadoNecesidad);
    }

    @Override
    public Necesidad save(Necesidad entidad) {
        return springDataRepository.save(entidad);
    }

    @Override
    public void delete(Long idNecesidad) {
        springDataRepository.deleteById(idNecesidad);
    }
}