package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Repository
@AllArgsConstructor
@Profile("test")
public class BienRepositoryImplMemory implements BienRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Bien> entidades = new ArrayList<>();
    @Override
    public List<Bien> findAll() {
        return new ArrayList<>(entidades);
    }

    @Override
    public List<Bien> findByID(List<Long> idsBienes) {
        List<Bien> entidadesEncontradas = new ArrayList<>();
        idsBienes.forEach(id -> {
            Bien entidad = findByID(id);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;
    }

    @Override
    public Bien findByID(Long idBien) {
        return entidades.stream().filter(entidad -> entidad.getId().equals(idBien)).findFirst().orElse(null);
    }

    @Override
    public List<Bien> findBySubcategoria(Long idSubcategoria) {
        if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(bien -> Objects.equals(bien.getSubcategoria().getId(), idSubcategoria))
                .toList();
    }

    @Override
    public List<Bien> findByTipoBien(String tipoBien) {
        if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(bien -> Objects.equals(bien.getTipoBien().name(), tipoBien))
                .toList();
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
    public void delete(Long idBien) {
        Bien entidad = findByID(idBien);
        entidades.remove(entidad);

    }
}
