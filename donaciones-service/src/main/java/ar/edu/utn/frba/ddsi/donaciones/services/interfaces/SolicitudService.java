package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.Solicitud;

import java.util.List;

public interface SolicitudService{
    SolicitudResponse create(SolicitudRequest request);
    SolicitudResponse update(Long id, SolicitudRequest request);
    List<SolicitudResponse> findAll();
    SolicitudResponse findByID(Long id);
    void delete(Long id);
    SolicitudResponse toResponse(Solicitud domain);
    List<Long> findByIDEntidadBeneficiaria(Long idEntidadBeneficiaria);
}
