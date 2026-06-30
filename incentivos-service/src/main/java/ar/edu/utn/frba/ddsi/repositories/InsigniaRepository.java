package ar.edu.utn.frba.ddsi.repositories;

import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public interface InsigniaRepository {

    public List<Insignia> buscarInsigniasObtenidas(Long id);
    public List<Insignia> findAll();
    public Optional<Insignia> findById(Long id);
    public Insignia save(Insignia insignia);
    public void delete(Insignia insignia);
}
