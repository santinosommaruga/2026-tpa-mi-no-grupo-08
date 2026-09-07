package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;

import java.util.List;

public interface NecesidadService{
    NecesidadResponse create(NecesidadRequest request);
    NecesidadResponse update(Long id, NecesidadRequest request);
    List<NecesidadResponse> findAll();
    NecesidadResponse findByID(Long id);
    void delete(Long id);
    NecesidadResponse toResponse(Necesidad domain);
    List<NecesidadResponse> findByIDSolicitud(Long idSolicitud);
}
