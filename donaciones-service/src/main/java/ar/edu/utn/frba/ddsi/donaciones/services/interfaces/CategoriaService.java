package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienesSegunCategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.data.SubcategoriasSegunCategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;

import java.util.List;

public interface CategoriaService
{
    CategoriaResponse create(CategoriaRequest request);
    CategoriaResponse update(Long idCategoria, CategoriaRequest request);

    List<CategoriaResponse> findAll();
    CategoriaResponse findByID(Long idCategoria);

    SubcategoriasSegunCategoriaResponse findSubcategorias(Long idCategoria);
    BienesSegunCategoriaResponse findBienes(Long idCategoria);

    CategoriaResponse toResponse(Categoria categoria);

    void delete(Long idCategoria);
}
