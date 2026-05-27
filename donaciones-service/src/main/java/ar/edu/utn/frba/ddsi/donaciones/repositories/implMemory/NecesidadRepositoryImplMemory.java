package ar.edu.utn.frba.ddsi.donaciones.repositories.implMemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.ItemNecesidad;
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
    List<ItemNecesidad> necesidades = new ArrayList<>();
    @Override
    public List<ItemNecesidad> findAll() {
        return new ArrayList<>(necesidades);
    }

    @Override
    public Optional<ItemNecesidad> findByID(Long id) {
        return necesidades.stream().filter(necesidad -> necesidad.getId().equals(id)).findFirst();
    }

    @Override
    public ItemNecesidad save(ItemNecesidad necesidad) {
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
    public void delete(ItemNecesidad necesidad) {
        if(necesidad.getId() == null) return;
        necesidades.removeIf(necesidadAlmacenada -> necesidadAlmacenada.getId().equals(necesidad.getId()));
    }
}
