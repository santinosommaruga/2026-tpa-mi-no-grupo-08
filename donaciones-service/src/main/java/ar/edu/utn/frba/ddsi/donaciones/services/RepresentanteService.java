package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.representante.CreateRepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.UpdateRepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;

import java.util.List;

public interface RepresentanteService {
    RepresentanteResponse crearRepresentante(CreateRepresentanteRequest request);
    void validateCreateRequest(CreateRepresentanteRequest request);
    void validateUpdateRequest(UpdateRepresentanteRequest request);
    RepresentanteResponse toResponse(Representante representante);
    List<RepresentanteResponse> findAll();
    RepresentanteResponse findByID(Long id);
    RepresentanteResponse actualizarRepresentante(Long id, UpdateRepresentanteRequest request);
    void deleteByID(Long id);

}
