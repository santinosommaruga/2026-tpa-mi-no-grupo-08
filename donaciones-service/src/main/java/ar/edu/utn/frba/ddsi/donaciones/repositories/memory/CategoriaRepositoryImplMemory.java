package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.CategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
@AllArgsConstructor
public class CategoriaRepositoryImplMemory implements CategoriaRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Categoria> entidades = new ArrayList<>();
    @Override
    public List<Categoria> findAll() {
        return List.of();
    }

    @Override
    public List<Categoria> findByID(List<Long> idsCategorias) {
        return List.of();
    }

    @Override
    public Categoria findByID(Long idCategoria) {
        return null;
    }

    @Override
    public Categoria save(Categoria entidad) {
        return null;
    }

    @Override
    public void delete(Long idCategoria) {
        Categoria entidad = findByID(idCategoria);
        entidades.remove(entidad);
    }
    /*private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Categoria> entidades = new ArrayList<>();


    @Override
    public Categoria create(String nombre) {
        Categoria categoria = new Categoria(generadorId.siguiente(), nombre);
        this.save(categoria);
        return categoria;
    }

    @Override
    public Categoria update(Long id, String nombre) {
        Categoria categoria = this.findByID(id);
        categoria.setNombre(nombre);
        this.save(categoria);
        return categoria;
    }

    @Override
    public List<Categoria> findAll() {
        return new ArrayList<>(entidades);
    }
    @Override
    public Categoria findByID(Long id) {
        return entidades.stream().filter(entidad -> entidad.getId().equals(id)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el repositorio"));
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
        Categoria entidad = findByID(id);
        entidades.remove(entidad);
    }
    @Override
    public Categoria findByName(String nombre) {
        // Esto lo saque de https://stackoverflow.com/questions/3322152/is-there-a-way-to-get-rid-of-accents-and-convert-a-whole-string-to-regular-lette
        String nombreNormalizado = Normalizer.normalize(nombre, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return this.findAll().stream()
                .filter(cat -> cat.getNombre().equalsIgnoreCase(nombreNormalizado))
                .findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró la categoría con nombre " + nombreNormalizado + " en el repositorio"));
    }*/
}
