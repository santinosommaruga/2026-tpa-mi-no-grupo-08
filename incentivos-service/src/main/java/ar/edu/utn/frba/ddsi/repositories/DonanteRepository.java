package ar.edu.utn.frba.ddsi.repositories;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public interface DonanteRepository {

    public Donante buscarDonante(Long id);
    public List<Donante> findAll();
    public Optional<Donante> findById(Long id);
    public Donante save(Donante donante);
    public void delete(Donante donante);
}
