package ar.edu.utn.frba.ddsi.repositories.impl;

import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.repositories.InsigniaRepository;
import ar.edu.utn.frba.ddsi.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InsigniaRepositoryInMemory implements InsigniaRepository {
    private List<Insignia> insignias = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();


    public List<Insignia> buscarInsigniasObtenidas(Long id){
        return null;
    }

    @Override
    public List<Insignia> findAll() {
        return new ArrayList<>(insignias);
    }

    @Override
    public Optional<Insignia> findById(Long id) {
        return insignias.stream().filter(c -> c.getId().equals(id)).findFirst();
    }

    @Override
    public Insignia save(Insignia insignia) {
        if (insignia.getId() == null) {
            insignia.setId(generadorId.siguiente());
            insignias.add(insignia);
            return insignia;
        }
        delete(insignia);
        insignias.add(insignia);
        return insignia;
    }

    @Override
    public void delete(Insignia insignia) {
        if (insignia.getId() == null) {
            return;
        }
        insignias.removeIf(i -> i.getId().equals(insignia.getId()));
    }

}
