package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.Solicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.TipoEstadoSolicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.TipoPlazoSolicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.TipoSolicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad.EstadoSolicitud;

import java.time.LocalDate;
import java.util.List;

public interface SolicitudRepository{
    List<Solicitud> findAll(LocalDate fechaInicio, LocalDate fechaFin);

    Solicitud findByID(Long idSolicitud);
    List<Solicitud> findByID(List<Long> idsSolicitudes);

    List<Solicitud> findByEstado(TipoEstadoSolicitud estado, LocalDate fechaInicio, LocalDate fechaFin);
    List<Solicitud> findByPlazo(TipoPlazoSolicitud plazo, LocalDate fechaInicio, LocalDate fechaFin);
    List<Solicitud> findByTipo(TipoSolicitud tipo, LocalDate fechaInicio, LocalDate fechaFin);
    List<Solicitud> findByEntidadBeneficiaria(Long idEntidadBeneficiaria, LocalDate fechaInicio, LocalDate fechaFin);

    Solicitud save(Solicitud entidad);

    EstadoSolicitud actualizarEstado(EstadoSolicitud estadoSolicitud);

    void delete(Long idSolicitud);
}