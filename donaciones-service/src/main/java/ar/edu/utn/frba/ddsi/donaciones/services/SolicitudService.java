package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.CreateSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.UpdateSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.SolicitudNecesidad;

import java.util.List;

public interface SolicitudService {
    SolicitudResponse crearSolicitud(CreateSolicitudRequest request);
    SolicitudResponse actualizarSolicitud(Long idSolicitud, UpdateSolicitudRequest request);
    List<SolicitudResponse> findAll();
    SolicitudResponse findByID(Long idSolicitud);
    void deleteByID(Long idSolicitud);
    SolicitudResponse toResponse(SolicitudNecesidad solicitud);
}
