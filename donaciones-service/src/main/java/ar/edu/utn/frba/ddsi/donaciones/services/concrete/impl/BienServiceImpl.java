package ar.edu.utn.frba.ddsi.donaciones.services.concrete.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.tipoBien.TipoBienData;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.*;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.CategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.BienService;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.CategoriaService;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.SubcategoriaService;
import ar.edu.utn.frba.ddsi.donaciones.utils.TipoBienHandler;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class BienServiceImpl implements BienService {
    private final BienRepository bienRepository;
    private final SubcategoriaRepository subcategoriaRepository;
    private final CategoriaRepository categoriaRepository;

    private final SubcategoriaService subcategoriaService;
    private final CategoriaService categoriaService;

    @Override
    public BienResponse create(BienRequest request) {
        validateRequest(request);
        Subcategoria subcategoriaDominio = this.getSubcategoriaDominio(request.subcategoria());
        TipoBien tipoBien = TipoBienHandler.getTipoBienOrThrow(request.tipoBien(), request.fechaVencimiento(), request.usado());
        Bien bien = bienRepository.save(new Bien(
                subcategoriaDominio.getId(),
                request.descripcion(),
                request.path_foto(),
                tipoBien
        ));
        return toResponse(bien);
    }
    private Subcategoria getSubcategoriaDominio(SubcategoriaRequest subReq) {
        Categoria categoria = categoriaRepository.findOrCreateByName(subReq.categoria().nombre());
        return subcategoriaRepository.findOrCreateByNameAndCategoria(subReq.nombre(), categoria);
    }
    private void validateRequest(BienRequest request) {
        if(request == null) throw new BusinessException("El body de la Necesidad no debe ser nulo");
        if(request.tipoBien() == null) throw new BusinessException("El Tipo de Bien no debe ser nulo");
        if(request.subcategoria() == null || request.subcategoria().nombre() == null) throw new BusinessException("La Subcategoria del Bien no debe ser nula");
        if(request.categoria() == null || request.categoria().nombre() == null) throw new BusinessException("La Subcategoria del Bien no debe ser nula");
    }
    @Override
    public BienResponse update(Long idBien, BienRequest request) {
        validateRequest(request);
        Bien bien = bienRepository.findByID(idBien);
        Subcategoria subcategoriaDominio = this.getSubcategoriaDominio(request.subcategoria());
        TipoBien tipoBien = TipoBienHandler.getTipoBienOrThrow(request.tipoBien(), request.fechaVencimiento(), request.usado());
        bien.setDescripcion(request.descripcion());
        bien.setPath_foto(request.path_foto());
        bien.setIdSubcategoria(subcategoriaDominio.getId());
        bien.setTipoBien(tipoBien);
        Bien bienActualizado = bienRepository.save(bien);
        return toResponse(bienActualizado);
    }

    @Override
    public List<BienResponse> findAll() {
        return bienRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public BienResponse findByID(Long idBien) {
        return toResponse(bienRepository.findByID(idBien));
    }

    @Override
    public void delete(Long idBien) {
        bienRepository.delete(idBien);
    }

    @Override
    public BienResponse toResponse(Bien bien) {
        TipoBienData tipoBien = TipoBienHandler.getTipoBienDataOrThrow(bien.getTipoBien());
        SubcategoriaResponse subcategoria = subcategoriaService.toResponse(subcategoriaRepository.findByID(bien.getIdSubcategoria()));
        CategoriaResponse categoria = categoriaService.toResponse(categoriaRepository.findByID(subcategoriaRepository.findByID(bien.getIdSubcategoria()).getId()));
        return new BienResponse(bien.getId(),
                bien.getDescripcion(),
                bien.getPath_foto(),
                categoria,
                subcategoria,
                tipoBien,
                tipoBien.fechaVencimiento(),
                tipoBien.usado());
    }


}
