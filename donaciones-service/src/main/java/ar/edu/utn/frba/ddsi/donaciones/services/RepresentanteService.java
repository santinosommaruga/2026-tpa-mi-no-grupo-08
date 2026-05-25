package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.representante.CreateRepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.representante.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;

public interface RepresentanteService {
    RepresentanteResponse crearRepresentante(CreateRepresentanteRequest request);
    void validateCreateRequest(CreateRepresentanteRequest request);
    RepresentanteResponse toResponse(Representante representante);
}
