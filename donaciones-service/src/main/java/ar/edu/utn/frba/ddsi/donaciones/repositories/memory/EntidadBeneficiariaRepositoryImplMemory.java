package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
@AllArgsConstructor
public class EntidadBeneficiariaRepositoryImplMemory implements EntidadBeneficiariaRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<EntidadBeneficiaria> entidades = new ArrayList<>();
    @Override
    public List<EntidadBeneficiaria> findAll() {
        return List.of();
    }

    @Override
    public List<EntidadBeneficiaria> findByID(List<Long> idsEntidadesBeneficiarias) {
        return List.of();
    }

    @Override
    public EntidadBeneficiaria findByID(Long idEntidadBeneficiaria) {
        return null;
    }

    @Override
    public EntidadBeneficiaria save(EntidadBeneficiaria entidad) {
        return null;
    }

    @Override
    public void delete(Long idEntidadBeneficiaria) {
        EntidadBeneficiaria entidad = findByID(idEntidadBeneficiaria);
        entidades.remove(entidad);
    }
    /*private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<EntidadBeneficiaria> entidades = new ArrayList<>();

    protected Long getID(EntidadBeneficiaria entidad) {
        return entidad.getId();
    }
    protected void setID(EntidadBeneficiaria entidad, Long id) {
        entidad.setId(id);
    }

    @Override
    public List<EntidadBeneficiaria> findAll() {
        return new ArrayList<>(entidades);
    }
    @Override
    public EntidadBeneficiaria findByID(Long id) {
        return entidades.stream().filter(entidad -> this.getID(entidad).equals(id)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el repositorio"));
    }
    @Override
    public List<EntidadBeneficiaria> findByID(List<Long> ids) {
        List<EntidadBeneficiaria> entidadesEncontradas = new ArrayList<>();
        if(ids == null || ids.isEmpty()) return entidadesEncontradas;
        ids.forEach(id -> {
            EntidadBeneficiaria entidad = findByID(id);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;
    }
    @Override
    public EntidadBeneficiaria save(EntidadBeneficiaria entidad) {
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
        EntidadBeneficiaria entidad = findByID(id);
        entidades.remove(entidad);
    }*/
}
