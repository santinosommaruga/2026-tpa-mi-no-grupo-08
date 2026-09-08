package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;

import java.util.List;

public interface SubcategoriaService{
    SubcategoriaResponse create(SubcategoriaRequest request);
    SubcategoriaResponse update(Long id, SubcategoriaRequest request);
    List<SubcategoriaResponse> findAll();
    SubcategoriaResponse findByID(Long id);
    void delete(Long id);
    SubcategoriaResponse toResponse(Subcategoria domain);
}
