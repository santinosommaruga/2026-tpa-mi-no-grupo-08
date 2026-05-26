package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.CreateEntidadBeneficiariaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.UpdateEntidadBeneficiariaRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.EntidadBeneficiaria;

import java.util.List;

public interface EntidadBeneficiariaService {
    EntidadBeneficiariaResponse crearEntidadBeneficiaria(CreateEntidadBeneficiariaRequest request);
    List<EntidadBeneficiariaResponse> findAll();
    EntidadBeneficiariaResponse findByID(Long idEntidadBeneficiaria);
    EntidadBeneficiariaResponse actualizarEntidadBeneficiaria(Long idEntidadBeneficiaria, UpdateEntidadBeneficiariaRequest request);
    void deleteByID(Long idEntidadBeneficiaria);
    EntidadBeneficiariaResponse toResponse(EntidadBeneficiaria entidadBeneficiaria);
}
