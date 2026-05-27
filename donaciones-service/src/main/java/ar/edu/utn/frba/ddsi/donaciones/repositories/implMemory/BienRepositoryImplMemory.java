package ar.edu.utn.frba.ddsi.donaciones.repositories.implMemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;
import ar.edu.utn.frba.ddsi.donaciones.repositories.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class BienRepositoryImplMemory implements BienRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    List<Bien> bienes = new ArrayList<>();
    @Override
    public List<Bien> findAll() {
        return new ArrayList<>(bienes);
    }

    @Override
    public Optional<Bien> findByID(Long id) {
        return bienes.stream().filter(bien -> bien.getId().equals(id)).findFirst();
    }

    @Override
    public Bien save(Bien bien) {
        if(bien.getId() == null) {
            bien.setId(generadorId.siguiente());
            bienes.add(bien);
            return bien;
        }
        delete(bien);
        bienes.add(bien);
        return bien;
    }

    @Override
    public void delete(Bien bien) {
        if(bien.getId() == null) return;
        bienes.removeIf(bienAlmacenado -> bienAlmacenado.getId().equals(bien.getId()));
    }
}
