package ar.edu.utn.frba.ddsi.donaciones.repositories.implMemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class SubcategoriaRepositoryImplMemory implements SubcategoriaRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    List<Subcategoria> subcategorias = new ArrayList<>();
    @Override
    public List<Subcategoria> findAll() {
        return new ArrayList<>(subcategorias);
    }
    @Override
    public Optional<Subcategoria> findByID(Long id) {
        return subcategorias.stream().filter(subcategoria -> subcategoria.getId().equals(id)).findFirst();
    }
    @Override
    public Subcategoria save(Subcategoria subcategoria) {
        if(subcategoria.getId() == null) {
            subcategoria.setId(generadorId.siguiente());
            subcategorias.add(subcategoria);
            return subcategoria;
        }
        delete(subcategoria);
        subcategorias.add(subcategoria);
        return subcategoria;
    }
    @Override
    public void delete(Subcategoria subcategoria) {
        if(subcategoria.getId() == null) return;
        subcategorias.removeIf(subcategoriaAlmacenada -> subcategoriaAlmacenada.getId().equals(subcategoria.getId()));
    }
}