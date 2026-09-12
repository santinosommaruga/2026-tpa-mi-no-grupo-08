package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.RepresentanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
@AllArgsConstructor
public class RepresentanteRepositoryImplMemory implements RepresentanteRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Representante> entidades = new ArrayList<>();
    @Override
    public List<Representante> findAll() {
        return List.of();
    }

    @Override
    public List<Representante> findByID(List<Long> idsRepresentantes) {
        return List.of();
    }

    @Override
    public Representante findByID(Long idRepresentante) {
        return null;
    }

    @Override
    public List<Representante> findByDonante(Long idDonante) {
        return List.of();
    }

    @Override
    public List<Representante> findByEntidadBeneficiaria(Long idEntidadBeneficiaria) {
        return List.of();
    }

    @Override
    public Representante save(Representante entidad) {
        return null;
    }

    @Override
    public void delete(Long idRepresentante) {
        Representante entidad = findByID(idRepresentante);
        entidades.remove(entidad);
    }
    /*private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Representante> entidades = new ArrayList<>();

    protected Long getID(Representante representante) {
        return representante.getId();
    }
    protected void setID(Representante representante, Long id) {
        representante.setId(id);
    }
    @Override
    public List<Representante> findAll() {
        return new ArrayList<>(entidades);
    }
    @Override
    public Representante findByID(Long id) {
        return entidades.stream().filter(entidad -> this.getID(entidad).equals(id)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el repositorio"));
    }
    @Override
    public List<Representante> findByID(List<Long> ids) {
        List<Representante> entidadesEncontradas = new ArrayList<>();
        if(ids == null || ids.isEmpty()) return entidadesEncontradas;
        ids.forEach(id -> {
            Representante entidad = findByID(id);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;
    }
    @Override
    public Representante save(Representante entidad) {
        if(getID(entidad) == null) {
            setID(entidad, generadorId.siguiente());
            entidades.add(entidad);
            return entidad;
        }
        delete(getID(entidad));
        entidades.add(entidad);
        return entidad;
    }
    @Override
    public void delete(Long id) {
        Representante entidad = findByID(id);
        entidades.remove(entidad);
    }*/
}
