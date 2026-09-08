package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;

import java.util.List;

public interface EntidadBeneficiariaRepository{
    List<EntidadBeneficiaria> findAll();
    List<EntidadBeneficiaria> findByID(List<Long> ids);
    EntidadBeneficiaria findByID(Long id);
    EntidadBeneficiaria save(EntidadBeneficiaria entidad);
    void delete(Long id);
}
