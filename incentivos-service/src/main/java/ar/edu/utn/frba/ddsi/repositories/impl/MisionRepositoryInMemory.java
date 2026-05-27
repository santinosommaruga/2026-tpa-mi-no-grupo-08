package ar.edu.utn.frba.ddsi.repositories.impl;

import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.repositories.MisionRepository;
import ar.edu.utn.frba.ddsi.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class MisionRepositoryInMemory implements MisionRepository {
    private List<Mision> misiones = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    public List<Mision> buscarMisionesCompletadas(Long id){
        return null;
    }

    @Override
    public List<Mision> findAll() {
        return new ArrayList<>(misiones);
    }

    @Override
    public Optional<Mision> findById(Long id) {
        return misiones.stream().filter(c -> c.getId().equals(id)).findFirst();
    }

    @Override
    public Mision save(Mision mision) {
        if (mision.getId() == null) {
            mision.setId(generadorId.siguiente());
            misiones.add(mision);
            return mision;
        }
        delete(mision);
        misiones.add(mision);
        return mision;    }

    @Override
    public void delete(Mision mision) {
        if (mision.getId() == null) {
            return;
        }
        misiones.removeIf(m -> m.getId().equals(mision.getId()));
    }
}
