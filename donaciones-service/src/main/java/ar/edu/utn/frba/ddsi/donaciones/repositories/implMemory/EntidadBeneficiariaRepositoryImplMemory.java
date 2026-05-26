package ar.edu.utn.frba.ddsi.donaciones.repositories.implMemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@AllArgsConstructor
public class EntidadBeneficiariaRepositoryImplMemory implements EntidadBeneficiariaRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    List<EntidadBeneficiaria> entidadesBeneficiarias = new ArrayList<>();
    @Override
    public List<EntidadBeneficiaria> findAll() {
        return new ArrayList<>(entidadesBeneficiarias);
    }
    @Override
    public Optional<EntidadBeneficiaria> findByID(Long id) {
        return entidadesBeneficiarias.stream().filter(entidadBeneficiaria -> entidadBeneficiaria.getId().equals(id)).findFirst();
    }
    @Override
    public EntidadBeneficiaria save(EntidadBeneficiaria entidadBeneficiaria) {
        if(entidadBeneficiaria.getId() == null) {
            entidadBeneficiaria.setId(generadorId.siguiente());
            entidadesBeneficiarias.add(entidadBeneficiaria);
            return entidadBeneficiaria;
        }
        delete(entidadBeneficiaria);
        entidadesBeneficiarias.add(entidadBeneficiaria);
        return entidadBeneficiaria;
    }
    @Override
    public void delete(EntidadBeneficiaria entidadBeneficiaria) {
        if(entidadBeneficiaria.getId() == null) return;
        entidadesBeneficiarias.removeIf(entidadAlmacenada -> entidadAlmacenada.getId().equals(entidadBeneficiaria.getId()));
    }
}
