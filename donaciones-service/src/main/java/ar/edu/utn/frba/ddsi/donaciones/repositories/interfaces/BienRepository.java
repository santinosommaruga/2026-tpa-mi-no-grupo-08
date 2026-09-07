package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;

import java.util.List;

public interface BienRepository{
    List<Bien> findAll();
    List<Bien> findByID(List<Long> ids);
    Bien findByID(Long id);
    Bien save(Bien entidad);
    void delete(Long id);
    Bien findOrCreate(BienRequest bien);
}
