package ar.edu.utn.frba.ddsi.donaciones.repositories.implMemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class DonacionRepositoryImplMemory implements DonacionRepository {

    private final List<Donacion> donaciones = new ArrayList<>();
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    @Override
    public List<Donacion> findAll() {
        return new ArrayList<>(donaciones);
    }
    @Override
    public Optional<Donacion> findByID(Long id) {
        return donaciones.stream().filter(donacionAlmacenada -> donacionAlmacenada.getId().equals(id)).findFirst();
    }
    @Override
    public Donacion save(Donacion donacion) {
        if(donacion.getId() == null) {
            donacion.setId(generadorId.siguiente());
            donaciones.add(donacion);
            return donacion;
        }
        delete(donacion);
        donaciones.add(donacion);
        return donacion;
    }

    @Override
    public void delete(Donacion donacion) {
        if(donacion.getId() == null) return;
        donaciones.removeIf(donacionAlmacenada -> donacionAlmacenada.getId().equals(donacion.getId()));
    }
}
