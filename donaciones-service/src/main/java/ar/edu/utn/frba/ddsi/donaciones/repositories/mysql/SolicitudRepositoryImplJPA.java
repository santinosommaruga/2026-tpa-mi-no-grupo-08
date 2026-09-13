package ar.edu.utn.frba.ddsi.donaciones.repositories.mysql;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.Solicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.TipoEstadoSolicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.TipoPlazoSolicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.TipoSolicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad.EstadoSolicitud;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.SolicitudRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring.SolicitudRepositorySpringData;
import jakarta.persistence.EntityManager;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
@Profile({"dev", "default"})
@AllArgsConstructor
public class SolicitudRepositoryImplJPA implements SolicitudRepository {

    private final SolicitudRepositorySpringData springDataRepository;
    private final EntityManager entityManager;

    @Override
    public List<Solicitud> findAll(LocalDate fechaInicio, LocalDate fechaFin) {
        return springDataRepository.findAllByRangoFechas(fechaInicio, fechaFin);
    }

    @Override
    public Solicitud findByID(Long idSolicitud) {
        return springDataRepository.findById(idSolicitud).orElse(null);
    }

    @Override
    public List<Solicitud> findByID(List<Long> idsSolicitudes) {
        if (idsSolicitudes == null || idsSolicitudes.isEmpty()) return List.of();
        return springDataRepository.findByIdIn(idsSolicitudes);
    }

    @Override
    public List<Solicitud> findByEstado(TipoEstadoSolicitud estado, LocalDate fechaInicio, LocalDate fechaFin) {
        return springDataRepository.findByEstadoAndRangoFechas(estado, fechaInicio, fechaFin);
    }

    @Override
    public List<Solicitud> findByPlazo(TipoPlazoSolicitud plazo, LocalDate fechaInicio, LocalDate fechaFin) {
        return springDataRepository.findByPlazoAndRangoFechas(plazo, fechaInicio, fechaFin);
    }

    @Override
    public List<Solicitud> findByTipo(TipoSolicitud tipo, LocalDate fechaInicio, LocalDate fechaFin) {
        return springDataRepository.findByTipoAndRangoFechas(tipo, fechaInicio, fechaFin);
    }

    @Override
    public List<Solicitud> findByEntidadBeneficiaria(Long idEntidadBeneficiaria, LocalDate fechaInicio, LocalDate fechaFin) {
        return springDataRepository.findByEntidadBeneficiariaIdAndRangoFechas(idEntidadBeneficiaria, fechaInicio, fechaFin);
    }

    @Override
    public Solicitud save(Solicitud entidad) {
        return springDataRepository.save(entidad);
    }

    @Override
    public EstadoSolicitud actualizarEstado(EstadoSolicitud estadoSolicitud) {
        return entityManager.merge(estadoSolicitud);
    }

    @Override
    public void delete(Long idSolicitud) {
        springDataRepository.deleteById(idSolicitud);
    }
}