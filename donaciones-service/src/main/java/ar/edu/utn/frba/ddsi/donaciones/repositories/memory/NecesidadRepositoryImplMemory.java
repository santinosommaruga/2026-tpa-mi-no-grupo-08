package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad.EstadoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
@AllArgsConstructor
public class NecesidadRepositoryImplMemory implements NecesidadRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Necesidad> entidades = new ArrayList<>();
    @Override
    public List<Necesidad> findAll(LocalDate fechaInicio, LocalDate fechaFin) {
        return List.of();
    }

    @Override
    public List<Necesidad> findByID(List<Long> ids) {
        return List.of();
    }

    @Override
    public Necesidad findByID(Long idNecesidad) {
        return null;
    }

    @Override
    public List<Necesidad> findBySolicitud(Long idSolicitud) {
        return List.of();
    }

    @Override
    public List<Necesidad> findByEstado(String estado, LocalDate fechaInicio, LocalDate fechaFin) {
        return List.of();
    }

    @Override
    public List<Necesidad> findBySubcategoria(Long idSubcategoria, LocalDate fechaInicio, LocalDate fechaFin) {
        return List.of();
    }

    @Override
    public EstadoNecesidad actualizarEstado(EstadoNecesidad estadoNecesidad) {
        return null;
    }

    @Override
    public Necesidad save(Necesidad entidad) {
        return null;
    }

    @Override
    public void delete(Long idNecesidad) {
        Necesidad entidad = findByID(idNecesidad);
        entidades.remove(entidad);
    }
    /*private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Necesidad> entidades = new ArrayList<>();

    protected Long getID(Necesidad necesidad) {
        return necesidad.getId();
    }
    protected void setID(Necesidad necesidad, Long id) {
        necesidad.setId(id);
    }

    @Override
    public List<Necesidad> findAll() {
        return new ArrayList<>(entidades);
    }
    @Override
    public Necesidad findByID(Long id) {
        return entidades.stream().filter(entidad -> this.getID(entidad).equals(id)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el repositorio"));
    }
    @Override
    public List<Necesidad> findByID(List<Long> ids) {
        List<Necesidad> entidadesEncontradas = new ArrayList<>();
        if(ids == null || ids.isEmpty()) return entidadesEncontradas;
        ids.forEach(id -> {
            Necesidad entidad = findByID(id);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;
    }
    @Override
    public Necesidad save(Necesidad entidad) {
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
        Necesidad entidad = findByID(id);
        entidades.remove(entidad);
    }
   @Override
    public void deleteBySolicitudId(Long idSolicitud) {
        List<Long> idsAEliminar = this.findAll().stream()
                .filter(item -> idSolicitud.equals(item.getSolicitud().getId()))
                .map(this::getID)
                .toList();
        idsAEliminar.forEach(this::delete);
    }
    @Override
    public List<Necesidad> findBySolicitudId(Long id) {
        return this.findAll().stream().filter(item -> id.equals(item.getSolicitud().getId())).toList();
    }*/
}
