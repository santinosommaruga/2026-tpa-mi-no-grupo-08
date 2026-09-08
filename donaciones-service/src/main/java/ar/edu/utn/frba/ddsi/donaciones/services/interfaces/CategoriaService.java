package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;

import java.util.List;

public interface CategoriaService
{
    CategoriaResponse create(CategoriaRequest request);
    CategoriaResponse update(Long id, CategoriaRequest request);
    List<CategoriaResponse> findAll();
    CategoriaResponse findByID(Long id);
    void delete(Long id);
    CategoriaResponse toResponse(Categoria domain);
}
