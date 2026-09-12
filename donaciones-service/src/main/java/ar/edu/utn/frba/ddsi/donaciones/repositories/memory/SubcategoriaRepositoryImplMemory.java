package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Unidad;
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
    @Override
    public List<Subcategoria> findAll() {
        return List.of();
    }

    @Override
    public Subcategoria findByID(Long idSubcategoria) {
        return null;
    }

    @Override
    public List<Subcategoria> findByID(List<Long> idsSubcategorias) {
        return List.of();
    }

    @Override
    public List<Subcategoria> findByCategoria(Long idCategoria) {
        return List.of();
    }

    @Override
    public Subcategoria save(Subcategoria entidad) {
        return null;
    }

    @Override
    public void delete(Long idSubcategoria) {

    }
    /*private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Subcategoria> entidades = new ArrayList<>();


    @Override
    public Subcategoria create(String nombre, Categoria categoria, Unidad unidad) {
        return null;
    }
    @Override
    public Subcategoria update(Long id, String nombre, Categoria categoria, Unidad unidad) {
        return null;
    }
    @Override
    public List<Subcategoria> findAll() {
        return new ArrayList<>(entidades);
    }
    @Override
    public Subcategoria findByID(Long id) {
        return entidades.stream().filter(entidad -> entidad.getId().equals(id)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el repositorio"));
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
        Subcategoria entidad = findByID(id);
        entidades.remove(entidad);
    }
    @Override
    public Subcategoria findByName(String nombre) {
        String subcategoriaNormalizada = Normalizer.normalize(nombre, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return this.findAll().stream()
                .filter(subcategoria -> subcategoria.getNombre().equalsIgnoreCase(subcategoriaNormalizada))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la subcategoria con nombre " + subcategoriaNormalizada + " en el repositorio"));
    }*/
}