package ar.edu.utn.frba.ddsi.repositories.mysql;

import ar.edu.utn.frba.ddsi.models.entities.Entrega.EntregaRecibida;
import ar.edu.utn.frba.ddsi.repositories.EntregaRecibidaRepository;
import ar.edu.utn.frba.ddsi.repositories.spring.EntregaRecibidaRepositorySpringData;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@AllArgsConstructor
public class EntregaRecibidaRepositoryImplJPA implements EntregaRecibidaRepository {
    private final EntregaRecibidaRepositorySpringData springDataRepository;

    @Override
    public EntregaRecibida save(EntregaRecibida entrega) {
        return springDataRepository.save(entrega);
    }

    @Override
    public List<EntregaRecibida> buscarPorDonante(Long idDonante) {
        return springDataRepository.findByIdDonante(idDonante);
    }

    @Override
    public long contarOrganizacionesAsistidas(Long idDonante) {
        return springDataRepository.contarOrganizacionesAsistidas(idDonante);
    }
}
