package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.HistorialEstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.HistorialEstadoDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
@Repository
@AllArgsConstructor
public class HistorialEstadoDonacionRepositoryImplMemory implements HistorialEstadoDonacionRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<HistorialEstadoDonacion> entidades = new ArrayList<>();

    protected Long getID(HistorialEstadoDonacion historialEstadoDonacion) {
        return historialEstadoDonacion.getId();
    }
    protected void setID(HistorialEstadoDonacion historialEstadoDonacion, Long id) {
        historialEstadoDonacion.setId(id);
    }

    @Override
    public List<HistorialEstadoDonacion> findAll() {
        return new ArrayList<>(entidades);
    }
    @Override
    public HistorialEstadoDonacion findByID(Long id) {
        return entidades.stream().filter(entidad -> this.getID(entidad).equals(id)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el repositorio"));
    }
    @Override
    public List<HistorialEstadoDonacion> findByID(List<Long> ids) {
        List<HistorialEstadoDonacion> entidadesEncontradas = new ArrayList<>();
        if(ids == null || ids.isEmpty()) return entidadesEncontradas;
        ids.forEach(id -> {
            HistorialEstadoDonacion entidad = findByID(id);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;
    }
    @Override
    public HistorialEstadoDonacion save(HistorialEstadoDonacion entidad) {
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
        HistorialEstadoDonacion entidad = findByID(id);
        entidades.remove(entidad);
    }
}
