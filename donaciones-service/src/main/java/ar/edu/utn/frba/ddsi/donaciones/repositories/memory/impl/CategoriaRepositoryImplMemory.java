package ar.edu.utn.frba.ddsi.donaciones.repositories.memory.impl;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.CategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.memory.GenericMemoryRepository;
import org.springframework.stereotype.Repository;

import java.text.Normalizer;
import java.util.Optional;

@Repository
public class CategoriaRepositoryImplMemory extends GenericMemoryRepository<Categoria> implements CategoriaRepository {
    @Override
    protected Long getID(Categoria categoria) {
        return categoria.getId();
    }
    @Override
    protected void setID(Categoria categoria, Long id) {
        categoria.setId(id);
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
