package ar.edu.utn.frba.ddsi.donaciones.repositories.mysql;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring.EntidadBeneficiariaRepositorySpringData;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile({"dev", "default"})
@AllArgsConstructor
public class EntidadBeneficiariaRepositoryImplJPA implements EntidadBeneficiariaRepository {

    private final EntidadBeneficiariaRepositorySpringData springDataRepository;

    @Override
    public List<EntidadBeneficiaria> findAll() {
        return springDataRepository.findAll();
    }

    @Override
    public List<EntidadBeneficiaria> findByID(List<Long> idsEntidadesBeneficiarias) {
        if (idsEntidadesBeneficiarias == null || idsEntidadesBeneficiarias.isEmpty()) return List.of();
        return springDataRepository.findByIdIn(idsEntidadesBeneficiarias);
    }

    @Override
    public EntidadBeneficiaria findByID(Long idEntidadBeneficiaria) {
        return springDataRepository.findById(idEntidadBeneficiaria).orElse(null);
    }

    @Override
    public EntidadBeneficiaria save(EntidadBeneficiaria entidad) {
        return springDataRepository.save(entidad);
    }

    @Override
    public void delete(Long idEntidadBeneficiaria) {
        springDataRepository.deleteById(idEntidadBeneficiaria);
    }
}
