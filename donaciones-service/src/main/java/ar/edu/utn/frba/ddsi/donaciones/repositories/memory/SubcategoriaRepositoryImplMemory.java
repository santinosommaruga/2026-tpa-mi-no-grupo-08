package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.SubcategoriaRepository;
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
public class SubcategoriaRepositoryImplMemory implements SubcategoriaRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Subcategoria> entidades = new ArrayList<>();
    @Override
    public List<Subcategoria> findAll() {
        return new ArrayList<>(entidades);
    }

    @Override
    public Subcategoria findByID(Long idSubcategoria) {
        return entidades.stream().filter(entidad -> entidad.getId().equals(idSubcategoria)).findFirst().orElse(null);
    }

    @Override
    public List<Subcategoria> findByID(List<Long> idsSubcategorias) {
        List<Subcategoria> entidadesEncontradas = new ArrayList<>();
        if(idsSubcategorias == null || idsSubcategorias.isEmpty()) return entidadesEncontradas;
        idsSubcategorias.forEach(id -> {
            Subcategoria entidad = findByID(id);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;
    }

    @Override
    public List<Subcategoria> findByCategoria(Long idCategoria) {
        if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(subcategoria -> Objects.equals(subcategoria.getCategoria().getId(), idCategoria))
                .toList();
    }

    @Override
    public Subcategoria save(Subcategoria entidad) {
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
    public void delete(Long idSubcategoria) {
        Subcategoria entidad = findByID(idSubcategoria);
        entidades.remove(entidad);
    }
}