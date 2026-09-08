package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.tipos.TipoBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;

import java.util.List;

public interface BienRepository{
    Bien create(Subcategoria subcategoria, String descripcion, String path_foto, TipoBien tipoBien);
    Bien update(Long id, Subcategoria subcategoria, String descripcion, String path_foto, TipoBien tipoBien);
    List<Bien> findAll();
    List<Bien> findByID(List<Long> ids);
    Bien findByID(Long id);
    Bien save(Bien entidad);
    void delete(Long id);
}
