package ar.edu.utn.frba.ddsi.donaciones.repositories.implMemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.PersonaJuridica;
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
    public List<Donante> findAll(String tipo) {
        if(tipo == null || tipo.isEmpty()) return new ArrayList<>(donantes);
        return donantes.stream().filter(donante -> {
            if("humano".equalsIgnoreCase(tipo.trim())) return donante instanceof PersonaHumana;
            if("juridico".equalsIgnoreCase(tipo.trim())) return donante instanceof PersonaJuridica;
            return false;
        }).toList();
    }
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
    public List<Donante> saveAll(List<Donante> donantes) {
        donantes.forEach(this::save);
        return donantes;
    }

    @Override
    public void delete(Donante donante) {
        if(donante.getId() == null) return;
        donantes.removeIf(donanteAlmacenado -> donanteAlmacenado.getId().equals(donante.getId()));
    }
}
