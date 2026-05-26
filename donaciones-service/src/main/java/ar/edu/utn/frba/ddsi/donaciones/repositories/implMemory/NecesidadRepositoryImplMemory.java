package ar.edu.utn.frba.ddsi.donaciones.repositories.implMemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.SolicitudNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
@Repository
@AllArgsConstructor
public class NecesidadRepositoryImplMemory implements NecesidadRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    List<SolicitudNecesidad> necesidades = new ArrayList<>();
    @Override
    public List<SolicitudNecesidad> findAll() {
        return new ArrayList<>(necesidades);
    }

    @Override
    public Optional<SolicitudNecesidad> findByID(Long id) {
        return necesidades.stream().filter(necesidad -> necesidad.getId().equals(id)).findFirst();
    }

    @Override
    public SolicitudNecesidad save(SolicitudNecesidad necesidad) {
        if(necesidad.getId() == null) {
            necesidad.setId(generadorId.siguiente());
            necesidades.add(necesidad);
            return necesidad;
        }
        delete(necesidad);
        necesidades.add(necesidad);
        return necesidad;
    }

    @Override
    public void delete(SolicitudNecesidad necesidad) {
        if(necesidad.getId() == null) return;
        necesidades.removeIf(necesidadAmacenada -> necesidadAmacenada.getId().equals(necesidad.getId()));
    }
}
