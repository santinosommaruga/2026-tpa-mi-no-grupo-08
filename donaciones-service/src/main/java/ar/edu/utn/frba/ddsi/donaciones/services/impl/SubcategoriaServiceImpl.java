package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.CategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.SubcategoriaService;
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
        return null;
        /*
        TODO: REVISAR
        validateRequest(request);
        Categoria categoriaDominio = this.getCategoriaDominio(request.categoria());
        Subcategoria subcategoria = new Subcategoria(request.nombre(), categoriaDominio);
        Subcategoria subcategoriaPersistida = subcategoriaRepository.save(subcategoria);
        return toResponse(subcategoriaPersistida);*/
    }

    @Override
    public SubcategoriaResponse update(Long id, SubcategoriaRequest request) {
        return null;
        /*
        TODO: REVISAR
        validateRequest(request);
        Subcategoria subcategoria = subcategoriaRepository.findByID(id);
        Categoria categoriaDominio = this.getCategoriaDominio(request.categoria());
        subcategoria.setNombre(request.nombre());
        subcategoria.setCategoria(categoriaDominio);
        Subcategoria subcategoriaActualizada = subcategoriaRepository.save(subcategoria);
        return toResponse(subcategoriaActualizada);*/
    }
    private Categoria getCategoriaDominio(CategoriaRequest categoriaRequest) {
        return null;
        //return categoriaRepository.findOrCreateByName(categoriaRequest.nombre());
    }
    private void validateRequest(SubcategoriaRequest request) {
        // TODO: REVISAR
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
        return null;
        /*
        TODO: REVISAR
        if (subcategoria == null) return null;
        return new SubcategoriaResponse(
                subcategoria.getId(),
                subcategoria.getNombre(),
                subcategoria.getCategoria().getId()
        );*/
    }
}
