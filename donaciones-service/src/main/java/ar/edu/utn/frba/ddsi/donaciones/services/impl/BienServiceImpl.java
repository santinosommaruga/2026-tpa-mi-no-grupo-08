package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.CreateBienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.TipoBienData;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.UpdateBienRequest;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.*;
import ar.edu.utn.frba.ddsi.donaciones.repositories.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.BienService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@AllArgsConstructor
public class BienServiceImpl implements BienService {
    private final BienRepository bienRepository;
    private final SubcategoriaRepository subcategoriaRepository;
    @Override
    public BienResponse crearBien(CreateBienRequest request) {
        validateCreateRequest(request);
        TipoBien tipoBien = getTipoBienOrThrow(request.tipoBien(), request.fechaVencimiento(), request.usado());
        Subcategoria subcategoria = getSubcategoriaOrThrow(request.idSubcategoria());
        Bien bien = new Bien(request.descripcion(), request.path_foto(), subcategoria, tipoBien);
        bienRepository.save(bien);
        return toResponse(bien);
    }
    private void validateCreateRequest(CreateBienRequest request) {
        if(request == null) throw new BusinessException("El body de la Necesidad no debe ser nulo");
        validateCommonFields(request.tipoBien(), request.idSubcategoria());
    }
    private void validateUpdateRequest(UpdateBienRequest request) {
        if(request == null) throw new BusinessException("El body de la Necesidad no debe ser nulo");
        validateCommonFields(request.tipoBien(), request.idSubcategoria());
    }
    private void validateCommonFields(String tipoBien, Long idSubcategoria) {
        if(tipoBien == null || tipoBien.isEmpty()) throw new BusinessException("El Tipo de Bien no debe ser nulo");
        if(idSubcategoria == null) throw new BusinessException("La Subcategoria del Bien no debe ser nula");
    }
    @Override
    public BienResponse actualizarBien(Long idBien, UpdateBienRequest request) {
        validateUpdateRequest(request);
        Bien bien = getBienOrThrow(idBien);
        TipoBien tipoBien = getTipoBienOrThrow(request.tipoBien(), request.fechaVencimiento(), request.usado());
        Subcategoria subcategoria = getSubcategoriaOrThrow(request.idSubcategoria());
        bien.actualizar(request, tipoBien, subcategoria);
        return toResponse(bien);
    }

    @Override
    public List<BienResponse> findAll() {
        return bienRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public BienResponse findByID(Long idBien) {
        return toResponse(getBienOrThrow(idBien));
    }

    @Override
    public void deleteByID(Long idBien) {
        Bien bien = getBienOrThrow(idBien);
        bienRepository.delete(bien);
    }

    @Override
    public BienResponse toResponse(Bien bien) {
        TipoBienData tipoBien = getTipoBienOrThrow(bien.getTipoBien());
        return new BienResponse(bien.getId(),
                bien.getDescripcion(),
                bien.getPath_foto(),
                bien.getSubcategoria().getId(),
                tipoBien.tipoBien(),
                tipoBien.fechaVencimiento(),
                tipoBien.usado());
    }
    private TipoBienData getTipoBienOrThrow(TipoBien tipoBien) {
        return switch (tipoBien) {
            case TipoPerecedero perecedero -> new TipoBienData("PERECEDERO", perecedero.getFechaDeExpiracion(), null);
            case TipoNormal normal -> new TipoBienData("NORMAL", null, null);
            case TipoEstadoUso estadoUso -> new TipoBienData("ESTADO_USO", null, estadoUso.isEstaUsado());
            default -> throw new ConflictException("El Tipo de Bien no es ni Perecedero, ni Estado de Uso, ni Normal");
        };
    }
    private TipoBien getTipoBienOrThrow(String tipoBien, LocalDate fechaVencimiento, Boolean usado) {
        return switch (tipoBien) {
            case "PERECEDERO" -> new TipoPerecedero(fechaVencimiento);
            case "NORMAL" -> new TipoNormal();
            case "ESTADO_USO" -> new TipoEstadoUso(usado);
            default -> throw new ConflictException("El Tipo de Bien no es ni Perecedero, ni Estado de Uso, ni Normal");
        };
    }
    private Bien getBienOrThrow(Long idBien) {
        return bienRepository.findByID(idBien).orElseThrow(() -> new ResourceNotFoundException("No se encontró el Bien con ID " + idBien));
    }
    private Subcategoria getSubcategoriaOrThrow(Long id) {
        return subcategoriaRepository.findByID(id).orElseThrow(() -> new ResourceNotFoundException("No se encontró la Subcategoria con ID " + id));
    }
}
