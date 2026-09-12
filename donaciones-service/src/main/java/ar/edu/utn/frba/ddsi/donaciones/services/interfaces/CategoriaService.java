package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.BienesSegunCategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.categoria.CategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.categoria.CategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.categoria.ColeccionCategoriasResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.data.SubcategoriasSegunCategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;

import java.util.List;

public interface CategoriaService
{
    CategoriaResponse create(CategoriaRequest request);
    CategoriaResponse update(Long idCategoria, CategoriaRequest request);

    ColeccionCategoriasResponse findAll();
    CategoriaResponse findByID(Long idCategoria);

    CategoriaResponse findOrCreate(CategoriaRequest categoria);

    SubcategoriasSegunCategoriaResponse findSubcategorias(Long idCategoria);
    BienesSegunCategoriaResponse findBienes(Long idCategoria);

    Categoria getCategoria(Long idCategoria);
    Categoria getCategoria(CategoriaRequest categoriaRequest);

    CategoriaResponse toResponse(Categoria categoria);

    void delete(Long idCategoria);
}
