package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.BienesSegunCategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.categoria.CategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.categoria.CategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.categoria.ColeccionCategoriasResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.data.SubcategoriasSegunCategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.CategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.BienService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.CategoriaService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.SubcategoriaService;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class CategoriaServiceImpl implements CategoriaService {

    private final SubcategoriaService subcategoriaService;
    private final BienService bienService;

    private final CategoriaRepository categoriaRepository;

    public CategoriaServiceImpl(@Lazy SubcategoriaService subcategoriaService,
                                @Lazy BienService bienService,
                                CategoriaRepository categoriaRepository) {
        this.subcategoriaService = subcategoriaService;
        this.bienService = bienService;
        this.categoriaRepository = categoriaRepository;
    }

    private void validateRequest(CategoriaRequest request) {

        if(request == null) throw new BusinessException("El body de la request no debe ser nulo");
        if(request.nombre() == null || request.nombre().isEmpty()) throw new BusinessException("La Categoria debe tener nombre");
    }
    @Override
    public Categoria getCategoria(Long idCategoria) {
        Categoria categoria = categoriaRepository.findByID(idCategoria);
        if(categoria == null) throw new ResourceNotFoundException("La Subcategoria con idSolicitud " + idCategoria + " no se encuentra en el repositorio");
        return categoria;
    }
    @Override
    public Categoria getCategoria(CategoriaRequest categoriaRequest) {
        CategoriaResponse categoriaResponse = this.findOrCreate(categoriaRequest);
        return categoriaRepository.findByID(categoriaResponse.idCategoria());
    }
    @Override
    public CategoriaResponse create(CategoriaRequest request) {
        validateRequest(request);
        Categoria categoria = new Categoria(null, request.nombre());
        categoriaRepository.save(categoria);
        return toResponse(categoria);
    }

    @Override
    public CategoriaResponse update(Long idCategoria, CategoriaRequest request) {
        validateRequest(request);
        Categoria categoria = this.getCategoria(idCategoria);
        categoria.setNombre(request.nombre());
        categoriaRepository.save(categoria);
        return toResponse(categoria);
    }

    @Override
    public ColeccionCategoriasResponse findAll() {
        List<CategoriaResponse> categorias = categoriaRepository.findAll().stream().map(this::toResponse).toList();
        return new ColeccionCategoriasResponse(categorias);
    }

    @Override
    public CategoriaResponse findByID(Long idCategoria) {
        Categoria categoria = this.getCategoria(idCategoria);
        return toResponse(categoria);
    }

    @Override
    public CategoriaResponse findOrCreate(CategoriaRequest categoriaRequest) {
        if (categoriaRequest == null) return null;
        if (categoriaRequest.idCategoria() == null) {
            return create(categoriaRequest);
        }
        Categoria categoria = categoriaRepository.findByID(categoriaRequest.idCategoria());
        return categoria != null ? toResponse(categoria) : create(categoriaRequest);
    }

    @Override
    public SubcategoriasSegunCategoriaResponse findSubcategorias(Long idCategoria) {
        return subcategoriaService.findByCategoria(idCategoria);
    }

    @Override
    public BienesSegunCategoriaResponse findBienes(Long idCategoria) {
        return bienService.findByCategoria(idCategoria);
    }

    @Override
    public void delete(Long idCategoria) {
        subcategoriaService.deleteByCategoria(idCategoria);
        categoriaRepository.delete(idCategoria);
    }

    @Override
    public CategoriaResponse toResponse(Categoria categoria) {
        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNombre()
        );
    }
}
