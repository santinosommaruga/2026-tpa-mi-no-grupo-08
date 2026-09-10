package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentantesSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentantesSegunEntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;

import java.util.List;

public interface RepresentanteService{
    RepresentanteResponse create(RepresentanteRequest request);
    RepresentanteResponse update(Long idRepresentante, RepresentanteRequest request);

    List<RepresentanteResponse> findAll();
    RepresentanteResponse findByID(Long idRepresentante);

    // todo esto lo usa el donante service
    RepresentantesSegunDonanteResponse findByDonante(Long idDonante);
    // todo esto lo usa el entidad beneficiaria service
    RepresentantesSegunEntidadBeneficiariaResponse findByEntidadBeneficiaria(Long idEntidadBeneficiaria);

    RepresentanteResponse toResponse(Representante representante);

    void delete(Long id);
}
