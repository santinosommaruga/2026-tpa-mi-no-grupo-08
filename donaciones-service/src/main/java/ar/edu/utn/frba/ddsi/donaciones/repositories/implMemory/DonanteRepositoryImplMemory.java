package ar.edu.utn.frba.ddsi.donaciones.repositories.implMemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonanteRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class DonanteRepositoryImplMemory implements DonanteRepository {
    List<Donante> donantes = new ArrayList<>();
    @Override
    public Optional<Donante> findByID(Long id) {
        return donantes.stream().filter(donante -> donante.getId().equals(id)).findFirst();
    }
}
