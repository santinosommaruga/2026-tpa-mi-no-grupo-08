package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Repository
@AllArgsConstructor
public class SubcategoriaRepositoryImplMemory implements SubcategoriaRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Subcategoria> entidades = new ArrayList<>();

    protected Long getID(Subcategoria subcategoria) {
        return subcategoria.getId();
    }
    protected void setID(Subcategoria subcategoria, Long id) {
        subcategoria.setId(id);
    }
    @Override
    public List<Subcategoria> findAll() {
        return new ArrayList<>(entidades);
    }
    @Override
    public Subcategoria findByID(Long id) {
        return entidades.stream().filter(entidad -> this.getID(entidad).equals(id)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el repositorio"));
    }
    @Override
    public List<Subcategoria> findByID(List<Long> ids) {
        List<Subcategoria> entidadesEncontradas = new ArrayList<>();
        if(ids == null || ids.isEmpty()) return entidadesEncontradas;
        ids.forEach(id -> {
            Subcategoria entidad = findByID(id);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;
    }
    @Override
    public Subcategoria save(Subcategoria entidad) {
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
        Subcategoria entidad = findByID(id);
        entidades.remove(entidad);
    }
    @Override
    public Subcategoria findOrCreateByName(String nombre) {
        // Esto lo saque de https://stackoverflow.com/questions/3322152/is-there-a-way-to-get-rid-of-accents-and-convert-a-whole-string-to-regular-lette
        String subcategoria_normalizada = Normalizer.normalize(nombre, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        // TODO podria ser mejor
        Subcategoria subcategoria = entidades.stream().filter(s -> Objects.equals(s.getNombre(), subcategoria_normalizada)).findFirst().orElseGet(() -> {
            Subcategoria nuevaSubcategoria = new Subcategoria(subcategoria_normalizada, null);
            return save(nuevaSubcategoria);
        });
        return subcategoria;
    }

    @Override
    public Subcategoria findOrCreateByNameAndCategoria(String nombre, Categoria categoria) {
        String subcategoriaNormalizada = Normalizer.normalize(nombre, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return this.findAll().stream()
                .filter(subcategoria -> subcategoria.getNombre().equalsIgnoreCase(subcategoriaNormalizada) &&
                        subcategoria.getCategoria() != null &&
                        categoria.getId().equals(subcategoria.getCategoria().getId()))
                .findFirst()
                .orElseGet(() -> this.save(new Subcategoria(subcategoriaNormalizada, categoria)));
    }
}