package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.NecesidadesSegunSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.ColeccionSolicitudesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudesSegunEntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.CambioEstadoSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.CambioEstadoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.EstadoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.SolicitudesSegunEstadoResponse;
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

    SolicitudResponse findOrCreate(SolicitudRequest solicitudRequest);

    SolicitudesSegunEstadoResponse findByEstado(String estado, LocalDate fechaInicio, LocalDate fechaFin);
    SolicitudesSegunPlazoResponse findByPlazo(String plazo, LocalDate fechaInicio, LocalDate fechaFin);
    SolicitudesSegunTipoResponse findByTipo(String tipo, LocalDate fechaInicio, LocalDate fechaFin);

    // todo esto lo usa el service de entidades beneficiarias
    SolicitudesSegunEntidadBeneficiariaResponse findByEntidadBeneficiaria(Long idEntidadBeneficiaria, LocalDate fechaInicio, LocalDate fechaFin);

    NecesidadesSegunSolicitudResponse findNecesidades(Long idSolicitud);

    CambioEstadoSolicitudResponse cambioEstadoSolicitud(Long idSolicitud, CambioEstadoSolicitudRequest request);
    EstadoSolicitudResponse getEstadoActualSolicitud(Long idSolicitud);
    HistorialEstadoSolicitudResponse getHistorialEstadosSolicitud(Long idSolicitud);

    CambioPlazoSolicitudResponse cambioPlazoSolicitud(Long idSolicitud, CambioPlazoSolicitudRequest request);

    CambioTipoSolicitudResponse cambioTipoSolicitud(Long idSolicitud, CambioTipoSolicitudRequest request);

    Solicitud getSolicitud(Long idSolicitud);
    Solicitud getSolicitud(SolicitudRequest solicitudRequest);

    SolicitudResponse toResponse(Solicitud solicitud);

    void delete(Long idSolicitud);

    void deleteByEntidadBeneficiaria(Long idEntidadBeneficiaria);
}
