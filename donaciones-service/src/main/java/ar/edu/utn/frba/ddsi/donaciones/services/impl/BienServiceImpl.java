package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.tipoBien.BienesSegunTipoBienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.tipoBien.BienesSegunTipoBienResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionesSegunBienResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunBienResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.TipoBienEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.*;
import ar.edu.utn.frba.ddsi.donaciones.utils.EnumHandler;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class BienServiceImpl implements BienService {

    private final CategoriaService categoriaService;
    private final SubcategoriaService subcategoriaService;
    private final DonacionSegmentadaService donacionSegmentadaService;
    private final DonacionService donacionService;

    private final BienRepository bienRepository;

    public BienServiceImpl(
            @Lazy CategoriaService categoriaService,
            @Lazy SubcategoriaService subcategoriaService,
            @Lazy DonacionSegmentadaService donacionSegmentadaService,
            @Lazy DonacionService donacionService,
            BienRepository bienRepository
    ) {
        this.categoriaService = categoriaService;
        this.subcategoriaService = subcategoriaService;
        this.donacionSegmentadaService = donacionSegmentadaService;
        this.donacionService = donacionService;
        this.bienRepository = bienRepository;
    }

    private void validateRequest(BienRequest request) {
        if(request == null) throw new BusinessException("El body de la request no debe ser nulo");
        if(request.descripcion() == null || request.descripcion().isEmpty()) throw new BusinessException("El Bien debe tener una descripcion");
        if(request.subcategoriaRequest() == null) throw new BusinessException("El Bien debe tener una Subcategoria");
        if(request.tipoBien() == null) throw new BusinessException("El Bien debe tener un tipo");
    }
    private void validateRequest(BienesSegunTipoBienRequest request) {
        if(request == null) throw new BusinessException("El body de la request no debe ser nulo");
        if(request.tipoBien() == null || request.tipoBien().isEmpty()) throw new BusinessException("El Tipo Bien no debe ser nulo");
    }
    private TipoBienEnum getTipoBien(String tipoBien) {
        return EnumHandler.getEnumValueOrThrow(TipoBienEnum.class, tipoBien);
    }
    @Override
    public Bien getBien(Long idBien) {
        Bien bien = bienRepository.findByID(idBien);
        if(bien == null) throw new ResourceNotFoundException("El bien con idSolicitud " + idBien + " no se encuentra en el repositorio");
        return bien;
    }
    @Override
    public Bien getBien(BienRequest bienRequest) {
        BienResponse bienResponse = this.findOrCreate(bienRequest);
        Subcategoria subcategoria = this.subcategoriaService.getSubcategoria(bienResponse.subcategoriaResponse().idSubcategoria());
        TipoBienEnum tipoBien = this.getTipoBien(bienResponse.tipoBien());
        Bien bien = new Bien(
                bienResponse.idBien(),
                subcategoria,
                bienResponse.descripcion(),
                bienResponse.path_foto(),
                tipoBien,
                bienResponse.usado(),
                bienResponse.fechaVencimiento()
        );
        return bien;
    }
    @Override
    public List<Bien> getBienes(List<BienRequest> bienes) {
        return bienes
                .stream()
                .map(this::getBien)
                .toList();
    }
    @Override
    public BienResponse create(BienRequest request) {
        this.validateRequest(request);

        TipoBienEnum tipoBien = this.getTipoBien(request.tipoBien());
        Subcategoria subcategoria = this.subcategoriaService.getSubcategoria(request.subcategoriaRequest());

        Bien bien = new Bien(
                null,
                subcategoria,
                request.descripcion(),
                request.path_foto(),
                tipoBien,
                request.usado(),
                request.fechaVencimiento()
        );
        bienRepository.save(bien);
        return toResponse(bien);
    }

    @Override
    public BienResponse update(Long idBien, BienRequest request) {
        this.validateRequest(request);
        TipoBienEnum tipoBien = getTipoBien(request.tipoBien());

        Subcategoria subcategoria = this.subcategoriaService.getSubcategoria(request.subcategoriaRequest());

        Bien bien = this.getBien(idBien);
        bien.setSubcategoria(subcategoria);
        bien.setTipoBien(tipoBien);
        bien.setDescripcion(request.descripcion());
        bien.setPath_foto(request.path_foto());
        bien.setFechaVencimiento(request.fechaVencimiento());
        bien.setUsado(request.usado());

        bienRepository.save(bien);

        return toResponse(bien);
    }

    @Override
    public ColeccionBienesResponse findAll() {
        List<BienResponse> bienes = bienRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
        return new ColeccionBienesResponse(bienes);
    }

    @Override
    public BienResponse findByID(Long idBien) {
        Bien bien = this.getBien(idBien);
        return toResponse(bien);
    }

    @Override
    public BienResponse findOrCreate(BienRequest bienRequest) {
        BienResponse bien = this.findByID(bienRequest.idBien());
        return bien == null? create(bienRequest) : bien;
    }

    @Override
    public DonacionesSegunBienResponse findDonaciones(Long idBien, LocalDate fechaInicio, LocalDate fechaFin) {
        return donacionService.findByBien(idBien, fechaInicio, fechaFin);
    }
    @Override
    public DonacionesSegmentadasSegunBienResponse findDonacionesSegmentadas(Long idBien, LocalDate fechaInicio, LocalDate fechaFin) {
        return donacionSegmentadaService.findByBien(idBien, fechaInicio, fechaFin);
    }

    @Override
    public BienesSegunSubcategoriaResponse findBySubcategoria(Long idSubcategoria) {

        Subcategoria subcategoria = this.subcategoriaService.getSubcategoria(idSubcategoria);
        List<BienResponse> bienes = bienRepository.findBySubcategoria(subcategoria.getId())
                .stream()
                .map(this::toResponse)
                .toList();
        return new BienesSegunSubcategoriaResponse(
                subcategoria.getId(),
                subcategoria.getNombre(),
                bienes
        );
    }

    @Override
    public BienesSegunCategoriaResponse findByCategoria(Long idCategoria) {
        Categoria categoria = categoriaService.getCategoria(idCategoria);
        List<Long> subcategorias = subcategoriaService.findByCategoria(idCategoria)
                .subcategorias()
                .stream()
                .map(SubcategoriaResponse::idSubcategoria)
                .toList();
        List<Bien> bienesEncontrados = new ArrayList<>();
        subcategorias.forEach(subcategoria -> bienesEncontrados.addAll(bienRepository.findBySubcategoria(subcategoria)));
        List<BienResponse> bienes = bienesEncontrados
                .stream()
                .map(this::toResponse)
                .toList();
        return new BienesSegunCategoriaResponse(
                categoria.getId(),
                categoria.getNombre(),
                bienes
        );
    }

    @Override
    public BienesSegunTipoBienResponse findByTipoBien(BienesSegunTipoBienRequest request) {
        this.validateRequest(request);
        TipoBienEnum tipoBien = this.getTipoBien(request.tipoBien());
        List<BienResponse> bienes = bienRepository.findByTipoBien(tipoBien.name())
                .stream()
                .map(this::toResponse)
                .toList();
        return new BienesSegunTipoBienResponse(tipoBien.name(), request.fechaVencimiento(), request.nuevo(), bienes);
    }

    @Override
    public void delete(Long idBien) {
        donacionSegmentadaService.deleteByBien(idBien);
        bienRepository.delete(idBien);
    }
    @Override
    public void deleteBySubcategoria(Long idSubcategoria) {
        this.findBySubcategoria(idSubcategoria)
                .bienes()
                .stream()
                .map(BienResponse::idBien)
                .forEach(this::delete);
    }

    @Override
    public BienResponse toResponse(Bien bien) {
        return new BienResponse(
                bien.getId(),
                subcategoriaService.toResponse(bien.getSubcategoria()),
                bien.getDescripcion(),
                bien.getPath_foto(),
                bien.getTipoBien().name(),
                bien.getFechaVencimiento(),
                bien.getUsado()
        );
    }
    @Override
    public List<BienResponse> toResponse(List<Bien> bienes) {
        return bienes
                .stream()
                .map(this::toResponse)
                .toList();
    }
}
