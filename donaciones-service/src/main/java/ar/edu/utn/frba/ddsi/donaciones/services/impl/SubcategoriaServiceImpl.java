package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienesSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.data.SubcategoriasSegunCategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.NecesidadesSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.SubcategoriaService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@AllArgsConstructor
public class SubcategoriaServiceImpl implements SubcategoriaService {
    /*private final SubcategoriaRepository subcategoriaRepository;
    private final CategoriaRepository categoriaRepository;*/

    @Override
    public SubcategoriaResponse create(SubcategoriaRequest request) {
        return null;
    }

    @Override
    public SubcategoriaResponse update(Long id, SubcategoriaRequest request) {
        return null;
    }

    @Override
    public List<SubcategoriaResponse> findAll() {
        return List.of();
    }

    @Override
    public SubcategoriaResponse findByID(Long id) {
        return null;
    }

    @Override
    public SubcategoriasSegunCategoriaResponse findByCategoria(Long idCategoria) {
        return null;
    }

    @Override
    public NecesidadesSegunSubcategoriaResponse findNecesidades(Long idSubcategoria) {
        return null;
    }

    @Override
    public DonacionesSegmentadasSegunSubcategoriaResponse findDonacionesSegmentadas(Long idSubcategoria) {
        return null;
    }

    @Override
    public BienesSegunSubcategoriaResponse findBienes(Long idSubcategoria) {
        return null;
    }

    @Override
    public void delete(Long id) {

    }

    @Override
    public SubcategoriaResponse toResponse(Subcategoria domain) {
        return null;
    }

    /*@Override
    public SubcategoriaResponse create(SubcategoriaRequest request) {
        return null;
        
        TODO: REVISAR
        validateRequest(request);
        Categoria categoriaDominio = this.getCategoriaDominio(request.categoria());
        Subcategoria subcategoria = new Subcategoria(request.nombre(), categoriaDominio);
        Subcategoria subcategoriaPersistida = subcategoriaRepository.save(subcategoria);
        return toResponse(subcategoriaPersistida);
    }

    @Override
    public SubcategoriaResponse update(Long id, SubcategoriaRequest request) {
        return null;
        
        TODO: REVISAR
        validateRequest(request);
        Subcategoria subcategoria = subcategoriaRepository.findByID(id);
        Categoria categoriaDominio = this.getCategoriaDominio(request.categoria());
        subcategoria.setNombre(request.nombre());
        subcategoria.setCategoria(categoriaDominio);
        Subcategoria subcategoriaActualizada = subcategoriaRepository.save(subcategoria);
        return toResponse(subcategoriaActualizada);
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
        
        TODO: REVISAR
        if (subcategoria == null) return null;
        return new SubcategoriaResponse(
                subcategoria.getId(),
                subcategoria.getNombre(),
                subcategoria.getCategoria().getId()
        );
    }*/
}
