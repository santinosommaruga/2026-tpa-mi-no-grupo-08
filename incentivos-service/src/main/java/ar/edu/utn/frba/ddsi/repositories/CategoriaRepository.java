package ar.edu.utn.frba.ddsi.repositories;

import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository {
    public List<Mision> buscarMisionesDeCategoriaCompletadas(Long id);
    public List<Categoria> findAll();
    public Optional<Categoria> findById(Long id);
    public Categoria save(Categoria categoria);
    public void delete(Categoria categoria);
}
