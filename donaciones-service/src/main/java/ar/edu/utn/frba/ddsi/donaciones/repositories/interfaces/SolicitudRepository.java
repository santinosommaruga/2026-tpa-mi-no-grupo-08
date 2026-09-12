package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.Solicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.TipoEstadoSolicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad.EstadoSolicitud;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface SolicitudRepository{
    List<Solicitud> findAll(LocalDate fechaInicio, LocalDate fechaFin);

    Solicitud findByID(Long idSolicitud);
    Solicitud findByID(List<Long> idsSolicitudes);

    List<Solicitud> findByEstado(String estado, LocalDate fechaInicio, LocalDate fechaFin);
    List<Solicitud> findByPlazo(String plazo, LocalDate fechaInicio, LocalDate fechaFin);
    List<Solicitud> findByTipo(String tipo, LocalDate fechaInicio, LocalDate fechaFin);
    List<Solicitud> findByEntidadBeneficiaria(Long idEntidadBeneficiaria, LocalDate fechaInicio, LocalDate fechaFin);

    Solicitud save(Solicitud entidad);

    EstadoSolicitud actualizarEstado(EstadoSolicitud estadoSolicitud);

    void delete(Long idSolicitud);
}