package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.CategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
@AllArgsConstructor
@Profile("test")
public class CategoriaRepositoryImplMemory implements CategoriaRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Categoria> entidades = new ArrayList<>();
    @Override
    public List<Categoria> findAll() {
        return new ArrayList<>(entidades);
    }

    @Override
    public List<Categoria> findByID(List<Long> idsCategorias) {
        List<Categoria> entidadesEncontradas = new ArrayList<>();
        idsCategorias.forEach(id -> {
            Categoria entidad = findByID(id);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;
    }

    @Override
    public Categoria findByID(Long idCategoria) {
        return entidades.stream().filter(entidad -> entidad.getId().equals(idCategoria)).findFirst().orElse(null);
    }

    @Override
    public Categoria save(Categoria entidad) {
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
    public void delete(Long idCategoria) {
        Categoria entidad = findByID(idCategoria);
        entidades.remove(entidad);
    }
}
