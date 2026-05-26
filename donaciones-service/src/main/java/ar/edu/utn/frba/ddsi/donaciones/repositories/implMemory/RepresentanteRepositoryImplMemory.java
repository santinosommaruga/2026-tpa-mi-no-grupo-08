package ar.edu.utn.frba.ddsi.donaciones.repositories.implMemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;
import ar.edu.utn.frba.ddsi.donaciones.repositories.RepresentanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class RepresentanteRepositoryImplMemory implements RepresentanteRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    List<Representante> representantes = new ArrayList<>();

    @Override
    public List<Representante> findAll() {
        return new ArrayList<>(representantes);
    }
    @Override
    public Optional<Representante> findByID(Long id)
    {
        return representantes.stream().filter(representante -> representante.getId().equals(id)).findFirst();
    }
    @Override
    public Representante save(Representante representante) {
        if(representante.getId() == null) {
            representante.setId(generadorId.siguiente());
            representantes.add(representante);
            return representante;
        }
        delete(representante);
        representantes.add(representante);
        return representante;
    }
    @Override
    public void delete(Representante representante) {
        if(representante.getId() == null) return;
        representantes.removeIf(representanteAlmacenado -> representanteAlmacenado.getId().equals(representante.getId()));
    }
}
