package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;

import java.util.List;

public interface DonanteRepository{
    List<Donante> findAll();
    List<Donante> findByID(List<Long> ids);
    Donante findByID(Long id);
    Donante save(Donante entidad);
    void delete(Long id);
    List<Donante> saveAll(List<Donante> donantes);
    List<Donante> findByTipo(String tipo);
}
