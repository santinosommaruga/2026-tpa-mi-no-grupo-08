package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.Solicitud;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.SolicitudRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
@AllArgsConstructor
public class SolicitudRepositoryImplMemory implements SolicitudRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Solicitud> entidades = new ArrayList<>();

    protected Long getID(Solicitud solicitud) {
        return solicitud.getId();
    }
    protected void setID(Solicitud solicitud, Long id) {
        solicitud.setId(id);
    }
    @Override
    public List<Solicitud> findAll() {
        return new ArrayList<>(entidades);
    }
    @Override
    public Solicitud findByID(Long id) {
        return entidades.stream().filter(entidad -> this.getID(entidad).equals(id)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el repositorio"));
    }
    @Override
    public List<Solicitud> findByID(List<Long> ids) {
        List<Solicitud> entidadesEncontradas = new ArrayList<>();
        if(ids == null || ids.isEmpty()) return entidadesEncontradas;
        ids.forEach(id -> {
            Solicitud entidad = findByID(id);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;
    }
    @Override
    public Solicitud save(Solicitud entidad) {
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
        Solicitud entidad = findByID(id);
        entidades.remove(entidad);
    }
    @Override
    public List<Long> findByIdEntidadBeneficiaria(Long idEntidadBeneficiaria) {
        return this.findAll().stream()
                .filter(solicitud -> idEntidadBeneficiaria.equals(solicitud.getEntidadSolicitante().getId()))
                .map(this::getID)
                .toList();
    }
}
