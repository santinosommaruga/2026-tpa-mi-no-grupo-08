package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.CategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@AllArgsConstructor
public class CategoriaRepositoryImplMemory implements CategoriaRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Categoria> entidades = new ArrayList<>();

    protected Long getID(Categoria categoria) {
        return categoria.getId();
    }
    protected void setID(Categoria categoria, Long id) {
        categoria.setId(id);
    }

    @Override
    public List<Categoria> findAll() {
        return new ArrayList<>(entidades);
    }
    @Override
    public Categoria findByID(Long id) {
        return entidades.stream().filter(entidad -> this.getID(entidad).equals(id)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el repositorio"));
    }
    @Override
    public List<Categoria> findByID(List<Long> ids) {
        List<Categoria> entidadesEncontradas = new ArrayList<>();
        if(ids == null || ids.isEmpty()) return entidadesEncontradas;
        ids.forEach(id -> {
            Categoria entidad = findByID(id);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;
    }
    @Override
    public Categoria save(Categoria entidad) {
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
        Categoria entidad = findByID(id);
        entidades.remove(entidad);
    }
    @Override
    public Categoria findOrCreateByName(String nombre) {
        // Esto lo saque de https://stackoverflow.com/questions/3322152/is-there-a-way-to-get-rid-of-accents-and-convert-a-whole-string-to-regular-lette
        String nombreNormalizado = Normalizer.normalize(nombre, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        Optional<Categoria> categoriaExistente = this.findAll().stream()
                .filter(cat -> cat.getNombre().equalsIgnoreCase(nombreNormalizado))
                .findFirst();
        if (categoriaExistente.isPresent()) {
            return categoriaExistente.get();
        }
        Categoria nuevaCategoria = new Categoria(nombreNormalizado);
        return this.save(nuevaCategoria);
    }
}
