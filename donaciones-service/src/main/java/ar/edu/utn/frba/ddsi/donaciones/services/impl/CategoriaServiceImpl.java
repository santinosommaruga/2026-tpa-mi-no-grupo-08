package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienesSegunCategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.data.SubcategoriasSegunCategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.CategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.CategoriaService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@AllArgsConstructor
public class CategoriaServiceImpl implements CategoriaService {
    //private final CategoriaRepository categoriaRepository;

    @Override
    public CategoriaResponse create(CategoriaRequest request) {
        return null;
    }

    @Override
    public CategoriaResponse update(Long idCategoria, CategoriaRequest request) {
        return null;
    }

    @Override
    public List<CategoriaResponse> findAll() {
        return List.of();
    }

    @Override
    public CategoriaResponse findByID(Long idCategoria) {
        return null;
    }

    @Override
    public SubcategoriasSegunCategoriaResponse findSubcategorias(Long idCategoria) {
        return null;
    }

    @Override
    public BienesSegunCategoriaResponse findBienes(Long idCategoria) {
        return null;
    }

    @Override
    public void delete(Long idCategoria) {

    }

    @Override
    public CategoriaResponse toResponse(Categoria categoria) {
        return null;
    }


    /*@Override
    public CategoriaResponse create(CategoriaRequest request) {
        return null;
        //TODO: REVISAR
        validateRequest(request);
        Categoria categoriaPersistida = categoriaRepository.create(request.nombre());
        return toResponse(categoriaPersistida);
    }

    @Override
    public CategoriaResponse update(Long id, CategoriaRequest request) {
        return null;
        //TODO: REVISAR
        validateRequest(request);
        Categoria categoria = categoriaRepository.findByID(id);
        categoria.setNombre(request.nombre());
        Categoria categoriaActualizada = categoriaRepository.save(categoria);
        return toResponse(categoriaActualizada);
    }

    @Override
    public List<CategoriaResponse> findAll() {
        return categoriaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public CategoriaResponse findByID(Long idCategoria) {
        return toResponse(categoriaRepository.findByID(idCategoria));
    }

    @Override
    public void delete(Long idCategoria) {
        categoriaRepository.delete(idCategoria);
    }
    private void validateRequest(CategoriaRequest request) {
        
        TODO: REVISAR
        if(request == null) throw new BusinessException("El body de la Categoria no debe ser nulo");
        if(request.nombre() == null || request.nombre().isEmpty()) throw new BusinessException("La Categoria debe tener nombre");
    }
    @Override
    public CategoriaResponse toResponse(Categoria categoria) {
        return null;
        //TODO: REVISAR
        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNombre()
        );
    }*/
}
