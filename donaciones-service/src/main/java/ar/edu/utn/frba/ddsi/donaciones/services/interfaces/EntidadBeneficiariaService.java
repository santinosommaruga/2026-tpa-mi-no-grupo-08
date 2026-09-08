package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;

import java.util.List;

public interface EntidadBeneficiariaService{
    EntidadBeneficiariaResponse create(EntidadBeneficiariaRequest request);
    EntidadBeneficiariaResponse update(Long id, EntidadBeneficiariaRequest request);
    List<EntidadBeneficiariaResponse> findAll();
    EntidadBeneficiariaResponse findByID(Long id);
    void delete(Long id);
    EntidadBeneficiariaResponse toResponse(EntidadBeneficiaria domain);
}
