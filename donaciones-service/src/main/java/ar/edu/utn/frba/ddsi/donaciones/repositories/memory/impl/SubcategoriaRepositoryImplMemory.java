package ar.edu.utn.frba.ddsi.donaciones.repositories.memory.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.memory.GenericMemoryRepository;
import org.springframework.stereotype.Repository;

import java.text.Normalizer;
import java.util.Objects;

@Repository
public class SubcategoriaRepositoryImplMemory extends GenericMemoryRepository<Subcategoria> implements SubcategoriaRepository {

    @Override
    protected Long getID(Subcategoria subcategoria) {
        return subcategoria.getId();
    }

    @Override
    protected void setID(Subcategoria subcategoria, Long id) {
        subcategoria.setId(id);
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