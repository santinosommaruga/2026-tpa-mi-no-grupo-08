package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.representantes.*;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.TipoRepresentado;

import java.util.List;

public interface RepresentanteService{
    RepresentanteResponse create(RepresentanteRequest request);
    RepresentanteResponse update(Long idRepresentante, RepresentanteRequest request);

    ColeccionRepresentantesResponse findAll();
    RepresentanteResponse findByID(Long idRepresentante);

    RepresentanteResponse findOrCreate(RepresentanteRequest request);
    List<RepresentanteResponse> createOrUpdate(Long id, String tipoRepresentado, List<RepresentanteRequest> representantes);

    // todo esto lo usa el donante service
    RepresentantesSegunDonanteResponse findByDonante(Long idDonante);
    // todo esto lo usa el entidad beneficiaria service
    RepresentantesSegunEntidadBeneficiariaResponse findByEntidadBeneficiaria(Long idEntidadBeneficiaria);

    Representante getRepresentante(Long idRepresentante);
    Representante getRepresentante(RepresentanteRequest representanteRequest);

    RepresentanteResponse asignarRepresentado(Long idEntidad, String tipoRepresentado, RepresentanteRequest representanteRequest);

    RepresentanteResponse toResponse(Representante representante);
    List<RepresentanteResponse> toResponse(List<Representante> representantes);

    void delete(Long idRepresentante);
    void deleteByRepresentado(Long idRepresentado, String tipoRepresentado, List<RepresentanteRequest> representantes);
    void deleteByRepresentado(Long idRepresentado, String tipoRepresentado);

}
