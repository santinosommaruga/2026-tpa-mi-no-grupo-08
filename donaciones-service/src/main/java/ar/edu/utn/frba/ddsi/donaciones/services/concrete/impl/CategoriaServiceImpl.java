package ar.edu.utn.frba.ddsi.donaciones.services.concrete.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.CategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.CategoriaService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@AllArgsConstructor
public class CategoriaServiceImpl implements CategoriaService {
    private final CategoriaRepository categoriaRepository;
    @Override
    public CategoriaResponse create(CategoriaRequest request) {
        validateRequest(request);
        Categoria categoria = new Categoria(request.nombre());
        Categoria categoriaPersistida = categoriaRepository.save(categoria);
        return toResponse(categoriaPersistida);
    }

    @Override
    public CategoriaResponse update(Long id, CategoriaRequest request) {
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
        if(request == null) throw new BusinessException("El body de la Categoria no debe ser nulo");
        if(request.nombre() == null || request.nombre().isEmpty()) throw new BusinessException("La Categoria debe tener nombre");
    }
    @Override
    public CategoriaResponse toResponse(Categoria categoria) {
        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNombre()
        );
    }
}
