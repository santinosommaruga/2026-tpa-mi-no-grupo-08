package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;

import java.util.List;

public interface RepresentanteService{
    RepresentanteResponse create(RepresentanteRequest request);
    RepresentanteResponse update(Long id, RepresentanteRequest request);
    List<RepresentanteResponse> findAll();
    RepresentanteResponse findByID(Long id);
    void delete(Long id);
    RepresentanteResponse toResponse(Representante domain);
}
