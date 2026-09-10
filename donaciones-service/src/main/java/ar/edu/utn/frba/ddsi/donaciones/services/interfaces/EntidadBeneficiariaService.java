package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentantesSegunEntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudesSegunEntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;

import java.util.List;

public interface EntidadBeneficiariaService{
    EntidadBeneficiariaResponse create(EntidadBeneficiariaRequest request);
    EntidadBeneficiariaResponse update(Long idEntidadBeneficiaria, EntidadBeneficiariaRequest request);

    List<EntidadBeneficiariaResponse> findAll();
    EntidadBeneficiariaResponse findByID(Long idEntidadBeneficiaria);

    SolicitudesSegunEntidadBeneficiariaResponse findSolicitudes(Long idEntidadBeneficiaria);
    RepresentantesSegunEntidadBeneficiariaResponse findRepresentantes(Long idEntidadBeneficiaria);

    EntidadBeneficiariaResponse toResponse(EntidadBeneficiaria entidadBeneficiaria);

    void delete(Long idEntidadBeneficiaria);
}
