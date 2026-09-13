package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.TipoRepresentado;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.RepresentanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Repository
@AllArgsConstructor
@Profile("test")
public class RepresentanteRepositoryImplMemory implements RepresentanteRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Representante> entidades = new ArrayList<>();
    @Override
    public List<Representante> findAll() {
        return new ArrayList<>(entidades);
    }

    @Override
    public List<Representante> findByID(List<Long> idsRepresentantes) {
        List<Representante> entidadesEncontradas = new ArrayList<>();
        if(idsRepresentantes == null || idsRepresentantes.isEmpty()) return entidadesEncontradas;
        idsRepresentantes.forEach(id -> {
            Representante entidad = findByID(id);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;

    }

    @Override
    public Representante findByID(Long idRepresentante) {
        return entidades.stream().filter(entidad -> entidad.getId().equals(idRepresentante)).findFirst().orElse(null);
    }

    @Override
    public List<Representante> findByDonante(Long idDonante) {
        if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(representante -> representante.getTipoRepresentado() == TipoRepresentado.DONANTE_JURIDICO)
                .filter(representante -> Objects.equals(representante.getIdRepresentado(), idDonante))
                .toList();
    }

    @Override
    public List<Representante> findByEntidadBeneficiaria(Long idEntidadBeneficiaria) {
        if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(representante -> representante.getTipoRepresentado() == TipoRepresentado.ENTIDAD_BENEFICIARIA)
                .filter(representante -> Objects.equals(representante.getIdRepresentado(), idEntidadBeneficiaria))
                .toList();
    }

    @Override
    public Representante save(Representante entidad) {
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
    public void delete(Long idRepresentante) {
        Representante entidad = findByID(idRepresentante);
        entidades.remove(entidad);
    }
}
