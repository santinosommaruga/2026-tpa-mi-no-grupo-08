package ar.edu.utn.frba.ddsi.repositories;

import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;

import java.util.List;
import java.util.Optional;

public interface MisionRepository {

    public List<Mision> buscarMisionesCompletadas(Long id);
    public List<Mision> findAll();
    public Optional<Mision> findById(Long id);
    public Mision save(Mision mision);
    public void delete(Mision mision);
}
