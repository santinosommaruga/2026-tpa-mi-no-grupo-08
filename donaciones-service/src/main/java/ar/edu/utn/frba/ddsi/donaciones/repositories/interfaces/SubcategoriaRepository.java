package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.data.SubcategoriasSegunCategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Unidad;

import java.util.List;

public interface SubcategoriaRepository{

    List<Subcategoria> findAll();

    Subcategoria findByID(Long idSubcategoria);
    List<Subcategoria> findByID(List<Long> idsSubcategorias);

    List<Subcategoria> findByCategoria(Long idCategoria);

    Subcategoria save(Subcategoria entidad);

    void delete(Long idSubcategoria);

}
