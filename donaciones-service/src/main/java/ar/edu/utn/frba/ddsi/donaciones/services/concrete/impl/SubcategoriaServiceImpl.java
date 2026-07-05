package ar.edu.utn.frba.ddsi.donaciones.services.concrete.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.CategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.CategoriaService;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.SubcategoriaService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@AllArgsConstructor
public class SubcategoriaServiceImpl implements SubcategoriaService {
    private final SubcategoriaRepository subcategoriaRepository;
    private final CategoriaRepository categoriaRepository;
    @Override
    public SubcategoriaResponse create(SubcategoriaRequest request) {
        validateRequest(request);
        Categoria categoriaDominio = this.getCategoriaDominio(request.categoria());
        Subcategoria subcategoria = new Subcategoria(request.nombre(), categoriaDominio);
        Subcategoria subcategoriaPersistida = subcategoriaRepository.save(subcategoria);
        return toResponse(subcategoriaPersistida);
    }

    @Override
    public SubcategoriaResponse update(Long id, SubcategoriaRequest request) {
        validateRequest(request);
        Subcategoria subcategoria = subcategoriaRepository.findByID(id);
        Categoria categoriaDominio = this.getCategoriaDominio(request.categoria());
        subcategoria.setNombre(request.nombre());
        subcategoria.setCategoria(categoriaDominio);
        Subcategoria subcategoriaActualizada = subcategoriaRepository.save(subcategoria);
        return toResponse(subcategoriaActualizada);
    }
    private Categoria getCategoriaDominio(CategoriaRequest categoriaRequest) {
        return categoriaRepository.findOrCreateByName(categoriaRequest.nombre());
    }
    private void validateRequest(SubcategoriaRequest request) {
        if(request == null) throw new BusinessException("El body de la Subcategoria no debe ser nulo");
        if(request.nombre() == null || request.nombre().isEmpty()) throw new BusinessException("La Subcategoria debe tener nombre");
        if(request.categoria() == null) throw new BusinessException("La Subcategoria debe tener una Categoria");
        if(request.categoria().nombre() == null || request.categoria().nombre().isEmpty()) throw new BusinessException("La Categoria debe tener nombre");
    }
    @Override
    public List<SubcategoriaResponse> findAll() {
        return subcategoriaRepository.findAll().stream().map(this::toResponse).toList();
    }
    @Override
    public SubcategoriaResponse findByID(Long idSubcategoria) {
        return toResponse(subcategoriaRepository.findByID(idSubcategoria));
    }
    @Override
    public void delete(Long idSubcategoria) {
        subcategoriaRepository.delete(idSubcategoria);
    }
    @Override
    public SubcategoriaResponse toResponse(Subcategoria subcategoria) {
        if (subcategoria == null) return null;
        return new SubcategoriaResponse(
                subcategoria.getId(),
                subcategoria.getNombre(),
                subcategoria.getCategoria().getId()
        );
    }
}
