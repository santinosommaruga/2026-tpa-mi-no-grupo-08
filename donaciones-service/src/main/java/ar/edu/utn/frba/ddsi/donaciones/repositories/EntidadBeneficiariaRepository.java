package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.EntidadBeneficiaria;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EntidadBeneficiariaRepository {
    List<EntidadBeneficiaria> findAll();
    Optional<EntidadBeneficiaria> findByID(Long id);
    EntidadBeneficiaria save(EntidadBeneficiaria entidadBeneficiaria);
    void delete(EntidadBeneficiaria entidadBeneficiaria);
}
