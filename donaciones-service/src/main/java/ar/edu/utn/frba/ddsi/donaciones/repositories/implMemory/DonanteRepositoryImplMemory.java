package ar.edu.utn.frba.ddsi.donaciones.repositories.implMemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class DonanteRepositoryImplMemory implements DonanteRepository {
    List<Donante> donantes = new ArrayList<>();
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    @Override
    public Optional<Donante> findByID(Long id) {
        return donantes.stream().filter(donante -> donante.getId().equals(id)).findFirst();
    }
    @Override
    public Donante save(Donante donante) {
        if(donante.getId() == null) {
            donante.setId(generadorId.siguiente());
            donantes.add(donante);
            return donante;
        }
        delete(donante);
        donantes.add(donante);
        return donante;
    }
    @Override
    public void delete(Donante donante) {
        if(donante.getId() == null) return;
        donantes.removeIf(donanteAlmacenado -> donanteAlmacenado.getId().equals(donante.getId()));
    }
}
