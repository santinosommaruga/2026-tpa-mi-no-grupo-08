package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.tipos.TipoBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;

import java.util.List;

public interface BienRepository{
    List<Bien> findAll();

    List<Bien> findByID(List<Long> idsBienes);
    Bien findByID(Long idBien);

    List<Bien> findBySubcategoria(Long idSubcategoria);
    List<Bien> findByTipoBien(String tipoBien);

    Bien save(Bien entidad);

    void delete(Long idBien);
}
