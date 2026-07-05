package ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.SolicitudNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.services.GenericService;

import java.util.List;

public interface SolicitudService extends GenericService<SolicitudNecesidad, SolicitudRequest, SolicitudResponse> {
    List<Long> findByIDEntidadBeneficiaria(Long idEntidadBeneficiaria);
}
