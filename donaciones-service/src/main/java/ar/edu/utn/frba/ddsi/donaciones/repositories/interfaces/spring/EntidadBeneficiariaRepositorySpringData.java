package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EntidadBeneficiariaRepositorySpringData extends JpaRepository<EntidadBeneficiaria, Long> {

    List<EntidadBeneficiaria> findByIdIn(List<Long> ids);
}
