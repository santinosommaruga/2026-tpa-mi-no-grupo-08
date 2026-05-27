package ar.edu.utn.frba.ddsi.repositories.impl;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class DonanteRepositoryImpl implements DonanteRepository {
    private List<Donante> donantes = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();


    @Override
    public Donante buscarDonante(Long id) {
        return donantes.stream().filter(donante -> donante.getId().equals(id)).findFirst().orElseThrow(() -> new RuntimeException("Donante no encontrado: " + id));
    }

    @Override
    public List<Donante> findAll() {
        return new ArrayList<>(donantes);
    }

    @Override
    public Donante findById(Long id) {
        return donantes.stream().filter(d -> d.getId().equals(id)).findFirst().get();
    }

    @Override
    public Donante save(Donante donante) {
        if (donante.getId() == null) {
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
        if (donante.getId() == null) {
            return;
        }
        donantes.removeIf(d -> d.getId().equals(donante.getId()));
    }

}
