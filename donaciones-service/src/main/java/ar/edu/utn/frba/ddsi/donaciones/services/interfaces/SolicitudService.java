package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.NecesidadesSegunSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.CambioEstadoSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.CambioEstadoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.estadoXsolicitud.SolicitudesSegunEstadoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.solicitudXestado.EstadoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.historial.HistorialEstadoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.plazo.CambioPlazoSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.plazo.CambioPlazoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.plazo.SolicitudesSegunPlazoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.tipo.CambioTipoSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.tipo.CambioTipoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.tipo.SolicitudesSegunTipoResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.Solicitud;

import java.time.LocalDate;

public interface SolicitudService{
    SolicitudResponse create(SolicitudRequest request);
    SolicitudResponse update(Long idSolicitud, SolicitudRequest request);

    ColeccionSolicitudesResponse findAll(LocalDate fechaInicio, LocalDate fechaFin);
    SolicitudResponse findByID(Long idSolicitud);
    SolicitudesSegunEstadoResponse findByEstado(String estado, LocalDate fechaInicio, LocalDate fechaFin);
    SolicitudesSegunPlazoResponse findByPlazo(String plazo);
    SolicitudesSegunTipoResponse findByTipo(String tipo);

    // todo esto lo usa el service de entidades beneficiarias
    SolicitudesSegunEntidadBeneficiariaResponse findByEntidadBeneficiaria(Long idEntidadBeneficiaria, LocalDate fechaInicio, LocalDate fechaFin);

    NecesidadesSegunSolicitudResponse findNecesidades(Long id);

    CambioEstadoSolicitudResponse cambioEstadoSolicitud(Long idSolicitud, CambioEstadoSolicitudRequest request);
    EstadoSolicitudResponse getEstadoSolicitud(Long idSolicitud);
    HistorialEstadoSolicitudResponse getHistorialEstadosSolicitud(Long idSolicitud);

    CambioPlazoSolicitudResponse cambioPlazoSolicitud(Long idSolicitud, CambioPlazoSolicitudRequest request);

    CambioTipoSolicitudResponse cambioTipoSolicitud(Long idSolicitud, CambioTipoSolicitudRequest request);

    SolicitudResponse toResponse(Solicitud solicitud);

    void delete(Long idSolicitud);
}
