package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.ColeccionEntidadesBeneficiariasResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representantes.RepresentantesSegunEntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudesSegunEntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;

import java.time.LocalDate;
import java.util.List;

public interface EntidadBeneficiariaService{
    EntidadBeneficiariaResponse create(EntidadBeneficiariaRequest request);
    EntidadBeneficiariaResponse update(Long idEntidadBeneficiaria, EntidadBeneficiariaRequest request);

    ColeccionEntidadesBeneficiariasResponse findAll();
    EntidadBeneficiariaResponse findByID(Long idEntidadBeneficiaria);

    EntidadBeneficiariaResponse findOrCreate(EntidadBeneficiariaRequest entidadBeneficiariaRequest);

    SolicitudesSegunEntidadBeneficiariaResponse findSolicitudes(Long idEntidadBeneficiaria, LocalDate fechaInicio, LocalDate fechaFin);
    RepresentantesSegunEntidadBeneficiariaResponse findRepresentantes(Long idEntidadBeneficiaria);

    EntidadBeneficiaria getEntidadBeneficiaria(Long idEntidadBeneficiaria);
    EntidadBeneficiaria getEntidadBeneficiaria(EntidadBeneficiariaRequest request);

    EntidadBeneficiariaResponse toResponse(EntidadBeneficiaria entidadBeneficiaria);

    void delete(Long idEntidadBeneficiaria);
}
