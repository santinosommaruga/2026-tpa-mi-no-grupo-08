package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;

import java.util.List;

public interface DonacionRepository{
    List<Donacion> findAll();
    List<Donacion> findByID(List<Long> ids);
    Donacion findByID(Long id);
    Donacion save(Donacion entidad);
    void delete(Long id);
}
