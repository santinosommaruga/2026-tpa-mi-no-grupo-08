package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.tipos.TipoBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
@AllArgsConstructor
public class BienRepositoryImplMemory implements BienRepository {
    @Override
    public List<Bien> findAll() {
        return List.of();
    }

    @Override
    public List<Bien> findByID(List<Long> idsBienes) {
        return List.of();
    }

    @Override
    public Bien findByID(Long idBien) {
        return null;
    }

    @Override
    public List<Bien> findBySubcategoria(Long idSubcategoria) {
        return List.of();
    }

    @Override
    public List<Bien> findByTipoBien(String tipoBien) {
        return List.of();
    }

    @Override
    public Bien save(Bien entidad) {
        return null;
    }

    @Override
    public void delete(Long idBien) {

    }
    /*private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Bien> entidades = new ArrayList<>();

    @Override
    public List<Bien> findAll() {
        return new ArrayList<>(entidades);
    }
    @Override
    public Bien findByID(Long id) {
        return entidades.stream().filter(entidad -> entidad.getId().equals(id)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el repositorio"));
    }
    @Override
    public List<Bien> findByID(List<Long> ids) {
        List<Bien> entidadesEncontradas = new ArrayList<>();
        if(ids == null || ids.isEmpty()) return entidadesEncontradas;
        ids.forEach(id -> {
            Bien entidad = findByID(id);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;
    }
    @Override
    public Bien save(Bien entidad) {
        if(entidad.getId() == null) {
            entidad.setId(generadorId.siguiente());
            entidades.add(entidad);
            return entidad;
        }
        delete(entidad.getId());
        entidades.add(entidad);
        return entidad;
    }
    @Override
    public void delete(Long id) {
        Bien entidad = findByID(id);
        entidades.remove(entidad);
    }*/
}
