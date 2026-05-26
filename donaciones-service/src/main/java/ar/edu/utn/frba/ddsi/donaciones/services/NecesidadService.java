package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.CreateNecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.UpdateNecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.SolicitudNecesidad;

import java.util.List;

public interface NecesidadService {
    NecesidadResponse crearNecesidad(CreateNecesidadRequest request);
    NecesidadResponse toResponse(SolicitudNecesidad necesidad);
    List<NecesidadResponse> findAll();
    NecesidadResponse findByID(Long id);
    NecesidadResponse actualizarNecesidad(Long id, UpdateNecesidadRequest request);
    void deleteByID(Long id);
}
