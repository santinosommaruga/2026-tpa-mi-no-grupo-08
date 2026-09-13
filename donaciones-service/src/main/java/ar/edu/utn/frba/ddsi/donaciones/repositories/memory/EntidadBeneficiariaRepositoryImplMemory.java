package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
@AllArgsConstructor
@Profile("test")
public class EntidadBeneficiariaRepositoryImplMemory implements EntidadBeneficiariaRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<EntidadBeneficiaria> entidades = new ArrayList<>();
    @Override
    public List<EntidadBeneficiaria> findAll() {
        return new ArrayList<>(entidades);
    }

    @Override
    public List<EntidadBeneficiaria> findByID(List<Long> idsEntidadesBeneficiarias) {
        List<EntidadBeneficiaria> entidadesEncontradas = new ArrayList<>();
        if(idsEntidadesBeneficiarias == null || idsEntidadesBeneficiarias.isEmpty()) return entidadesEncontradas;
        idsEntidadesBeneficiarias.forEach(id -> {
            EntidadBeneficiaria entidad = findByID(id);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;
    }

    @Override
    public EntidadBeneficiaria findByID(Long idEntidadBeneficiaria) {
        return entidades.stream().filter(entidad -> entidad.getId().equals(idEntidadBeneficiaria)).findFirst().orElse(null);
    }

    @Override
    public EntidadBeneficiaria save(EntidadBeneficiaria entidad) {
        if(entidad.getId() == null) {
            entidad.setId(generadorId.siguiente());
            entidades.add(entidad);
            return entidad;
        }
        delete(entidad.getId());
        entidades.add(entidad);
        return entidad;
    }

    @Override
    public void delete(Long idEntidadBeneficiaria) {
        EntidadBeneficiaria entidad = findByID(idEntidadBeneficiaria);
        entidades.remove(entidad);
    }
}
