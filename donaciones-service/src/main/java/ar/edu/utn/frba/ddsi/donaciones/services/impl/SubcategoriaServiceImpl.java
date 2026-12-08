package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.BienesSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.ColeccionSubcategoriasResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.data.SubcategoriasSegunCategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.NecesidadesSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.Solicitud;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.*;
import ar.edu.utn.frba.ddsi.donaciones.utils.EnumHandler;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class SubcategoriaServiceImpl implements SubcategoriaService {

    private final NecesidadService necesidadService;
    private final DonacionSegmentadaService donacionSegmentadaService;
    private final BienService bienService;
    private final CategoriaService categoriaService;

    private final SubcategoriaRepository subcategoriaRepository;

    public SubcategoriaServiceImpl(
            @Lazy NecesidadService necesidadService,
            @Lazy DonacionSegmentadaService donacionSegmentadaService,
            @Lazy BienService bienService,
            @Lazy CategoriaService categoriaService,
            SubcategoriaRepository subcategoriaRepository) {
        this.necesidadService = necesidadService;
        this.donacionSegmentadaService = donacionSegmentadaService;
        this.bienService = bienService;
        this.categoriaService = categoriaService;
        this.subcategoriaRepository = subcategoriaRepository;
    }

    private void validateRequest(SubcategoriaRequest request) {
        if(request == null) throw new BusinessException("El body de la request no debe ser nulo");
        if(request.nombre() == null || request.nombre().isEmpty()) throw new BusinessException("La Subcategoria debe tener nombre");
        if(request.categoriaRequest() == null) throw new BusinessException("La Subcategoria debe tener una Categoria");
    }
    @Override
    public Subcategoria getSubcategoria(Long idSubcategoria) {
        Subcategoria subcategoria = subcategoriaRepository.findByID(idSubcategoria);
        if(subcategoria == null) throw new ResourceNotFoundException("La Subcategoria con idSolicitud " + idSubcategoria + " no se encuentra en el repositorio");
        return subcategoria;
    }
    @Override
    public Subcategoria getSubcategoria(SubcategoriaRequest subcategoriaRequest) {
        SubcategoriaResponse subcategoriaResponse = this.findOrCreate(subcategoriaRequest);
        return subcategoriaRepository.findByID(subcategoriaResponse.idSubcategoria());
    }

    private Unidad getUnidad(String unidad) {
        return EnumHandler.getEnumValueOrThrow(Unidad.class, unidad);
    }
    @Override
    public SubcategoriaResponse toResponse(Subcategoria subcategoria) {
        if (subcategoria == null) return null;
        return new SubcategoriaResponse(
                subcategoria.getId(),
                categoriaService.toResponse(subcategoria.getCategoria()),
                subcategoria.getNombre(),
                subcategoria.getUnidad().name()
        );
    }
    @Override
    public SubcategoriaResponse create(SubcategoriaRequest request) {
        validateRequest(request);

        Categoria categoria = categoriaService.getCategoria(request.categoriaRequest());

        Unidad unidad = this.getUnidad(request.unidad());

        Subcategoria subcategoria = new Subcategoria(null, request.nombre(), categoria, unidad);

        Subcategoria subcategoriaPersistida = subcategoriaRepository.save(subcategoria);

        return toResponse(subcategoriaPersistida);
    }
    @Override
    public SubcategoriaResponse update(Long idSubcategoria, SubcategoriaRequest request) {
        validateRequest(request);

        Subcategoria subcategoria = this.getSubcategoria(idSubcategoria);

        Categoria categoria = categoriaService.getCategoria(request.categoriaRequest());

        Unidad unidad = this.getUnidad(request.unidad());

        subcategoria.setNombre(request.nombre());
        subcategoria.setCategoria(categoria);
        subcategoria.setUnidad(unidad);

        Subcategoria subcategoriaActualizada = subcategoriaRepository.save(subcategoria);

        return toResponse(subcategoriaActualizada);
    }

    @Override
    @Transactional(readOnly = true)
    public ColeccionSubcategoriasResponse findAll() {
        List<SubcategoriaResponse> subcategorias = subcategoriaRepository.findAll().stream().map(this::toResponse).toList();
        return new ColeccionSubcategoriasResponse(subcategorias);
    }

    @Override
    public SubcategoriaResponse findByID(Long idSubcategoria) {
        Subcategoria subcategoria = this.getSubcategoria(idSubcategoria);
        return toResponse(subcategoria);
    }
    @Override
    public SubcategoriaResponse findOrCreate(SubcategoriaRequest subcategoriaRequest) {
        if (subcategoriaRequest == null) return null;
        if (subcategoriaRequest.idSubcategoria() == null) {
            return create(subcategoriaRequest);
        }
        Subcategoria subcategoria = subcategoriaRepository.findByID(subcategoriaRequest.idSubcategoria());
        return subcategoria != null ? toResponse(subcategoria) : create(subcategoriaRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public SubcategoriasSegunCategoriaResponse findByCategoria(Long idCategoria) {
        Categoria categoria = categoriaService.getCategoria(idCategoria);
        List<SubcategoriaResponse> subcategorias = subcategoriaRepository.findByCategoria(categoria.getId()).stream().map(this::toResponse).toList();
        return new SubcategoriasSegunCategoriaResponse(categoriaService.toResponse(categoria), subcategorias);
    }

    @Override
    public NecesidadesSegunSubcategoriaResponse findNecesidades(Long idSubcategoria, LocalDate fechaInicio, LocalDate fechaFin) {
        return necesidadService.findBySubcategoria(idSubcategoria, fechaInicio, fechaFin);
    }

    @Override
    public DonacionesSegmentadasSegunSubcategoriaResponse findDonacionesSegmentadas(Long idSubcategoria, LocalDate fechaInicio, LocalDate fechaFin) {
        return donacionSegmentadaService.findBySubcategoria(idSubcategoria, fechaInicio, fechaFin);
    }

    @Override
    public BienesSegunSubcategoriaResponse findBienes(Long idSubcategoria) {
        return bienService.findBySubcategoria(idSubcategoria);
    }

    @Override
    public void delete(Long idSubcategoria) {
        necesidadService.deleteBySubcategoria(idSubcategoria);
        bienService.deleteBySubcategoria(idSubcategoria);
        subcategoriaRepository.delete(idSubcategoria);
    }
    @Override
    public void deleteByCategoria(Long idCategoria) {
        this.findByCategoria(idCategoria)
            .subcategorias()
            .stream()
            .map(SubcategoriaResponse::idSubcategoria)
            .forEach(this::delete);
    }
}
