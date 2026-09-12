package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;

import java.util.List;

public interface EntidadBeneficiariaRepository{
    List<EntidadBeneficiaria> findAll();

    List<EntidadBeneficiaria> findByID(List<Long> idsEntidadesBeneficiarias);
    EntidadBeneficiaria findByID(Long idEntidadBeneficiaria);

    EntidadBeneficiaria save(EntidadBeneficiaria entidad);

    void delete(Long idEntidadBeneficiaria);
}
