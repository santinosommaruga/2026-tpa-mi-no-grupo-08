package ar.edu.utn.frba.ddsi.donaciones.repositories.mysql;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.RepresentanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring.RepresentanteRepositorySpringData;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile({"dev", "default"})
@AllArgsConstructor
public class RepresentanteRepositoryImplJPA implements RepresentanteRepository {

    private final RepresentanteRepositorySpringData springDataRepository;

    @Override
    public List<Representante> findAll() {
        return springDataRepository.findAll();
    }

    @Override
    public List<Representante> findByID(List<Long> idsRepresentantes) {
        if (idsRepresentantes == null || idsRepresentantes.isEmpty()) return List.of();
        return springDataRepository.findByIdIn(idsRepresentantes);
    }

    @Override
    public Representante findByID(Long idRepresentante) {
        return springDataRepository.findById(idRepresentante).orElse(null);
    }

    @Override
    public List<Representante> findByDonante(Long idDonante) {
        return springDataRepository.findByDonanteId(idDonante);
    }

    @Override
    public List<Representante> findByEntidadBeneficiaria(Long idEntidadBeneficiaria) {
        return springDataRepository.findByEntidadBeneficiariaId(idEntidadBeneficiaria);
    }

    @Override
    public Representante save(Representante entidad) {
        return springDataRepository.save(entidad);
    }

    @Override
    public void delete(Long idRepresentante) {
        springDataRepository.deleteById(idRepresentante);
    }
}
