package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
@AllArgsConstructor
public class DonacionRepositoryImplMemory implements DonacionRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Donacion> entidades = new ArrayList<>();
    @Override
    public List<Donacion> findAll(LocalDate fechaInicio, LocalDate fechaFin) {
        return List.of();
    }

    @Override
    public Donacion findByID(Long idDonacion) {
        return null;
    }

    @Override
    public List<Donacion> findByID(List<Long> idsDonaciones) {
        return List.of();
    }

    @Override
    public List<Donacion> findByBien(Long idBien, LocalDate fechaInicio, LocalDate fechaFin) {
        return List.of();
    }

    @Override
    public List<Donacion> findByDonante(Long idDonante, LocalDate fechaInicio, LocalDate fechaFin) {
        return List.of();
    }

    @Override
    public Donacion save(Donacion entidad) {
        return null;
    }

    @Override
    public void delete(Long idDonacion) {
        Donacion entidad = findByID(idDonacion);
        entidades.remove(entidad);

    }
    /*private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Donacion> entidades = new ArrayList<>();

    protected Long getID(Donacion donacion) {
        return donacion.getId();
    }
    protected void setID(Donacion donacion, Long id) {
        donacion.setId(id);
    }

    @Override
    public List<Donacion> findAll() {
        return new ArrayList<>(entidades);
    }
    @Override
    public Donacion findByID(Long id) {
        return entidades.stream().filter(entidad -> this.getID(entidad).equals(id)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el repositorio"));
    }
    @Override
    public List<Donacion> findByID(List<Long> ids) {
        List<Donacion> entidadesEncontradas = new ArrayList<>();
        if(ids == null || ids.isEmpty()) return entidadesEncontradas;
        ids.forEach(id -> {
            Donacion entidad = findByID(id);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;
    }
    @Override
    public Donacion save(Donacion entidad) {
        if(getID(entidad) == null) {
            setID(entidad, generadorId.siguiente());
            entidades.add(entidad);
            return entidad;
        }
        delete(getID(entidad));
        entidades.add(entidad);
        return entidad;
    }
    @Override
    public void delete(Long id) {
        Donacion entidad = findByID(id);
        entidades.remove(entidad);
    }*/
}
