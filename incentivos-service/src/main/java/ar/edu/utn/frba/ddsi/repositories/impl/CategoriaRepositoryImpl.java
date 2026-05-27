package ar.edu.utn.frba.ddsi.repositories.impl;

import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class CategoriaRepositoryImpl implements CategoriaRepository {
    private List<Categoria> categorias = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();


    @Override
    public List<Categoria> findAll() {
        return new ArrayList<>(categorias);
    }

    @Override
    public Optional<Categoria> findById(Long id) {
        return categorias.stream().filter(c -> c.getId().equals(id)).findFirst();
    }

    @Override
    public Categoria save(Categoria categoria) {
        if (categoria.getId() == null) {
            categoria.setId(generadorId.siguiente());
            categorias.add(categoria);
            return categoria;
        }
        delete(categoria);
        categorias.add(categoria);
        return categoria;
    }

    @Override
    public void delete(Categoria categoria) {
        if (categoria.getId() == null) {
            return;
        }
        categorias.removeIf(c -> c.getId().equals(categoria.getId()));
    }

    @Override
    public List<Mision> buscarMisionesDeCategoriaCompletadas(Long id) {
        return this.findById(id).get().getMisiones().stream().filter(m -> m.getEstado() == EstadoMision.COMPLETADA).toList();
    }
}
