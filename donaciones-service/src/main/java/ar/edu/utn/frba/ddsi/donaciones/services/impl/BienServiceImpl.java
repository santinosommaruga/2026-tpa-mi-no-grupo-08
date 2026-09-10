package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienesSegunCategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienesSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.tipoBien.BienesSegunTipoBienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.tipoBien.BienesSegunTipoBienResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.BienService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class BienServiceImpl implements BienService {
    /*private final BienRepository bienRepository;
    private final SubcategoriaRepository subcategoriaRepository;
    private final CategoriaRepository categoriaRepository;

    private final SubcategoriaService subcategoriaService;
    private final CategoriaService categoriaService;*/

    @Override
    public BienResponse create(BienRequest request) {
        return null;
    }

    @Override
    public BienResponse update(Long id, BienRequest request) {
        return null;
    }

    @Override
    public List<BienResponse> findAll() {
        return List.of();
    }

    @Override
    public BienResponse findByID(Long id) {
        return null;
    }

    @Override
    public BienesSegunSubcategoriaResponse findBySubcategoria(Long idSubcategoria) {
        return null;
    }

    @Override
    public BienesSegunCategoriaResponse findByCategoria(Long idCategoria) {
        return null;
    }

    @Override
    public BienesSegunTipoBienResponse findByTipoBien(BienesSegunTipoBienRequest request) {
        return null;
    }

    @Override
    public void delete(Long id) {

    }

    @Override
    public BienResponse toResponse(Bien domain) {
        return null;
    }

    /*@Override
    public BienResponse create(BienRequest request) {
        return null;
        //TODO: REVISAR
        /*validateRequest(request);
        Subcategoria subcategoria = this.getSubcategoria(request.subcategoria());
        TipoBien tipoBien = TipoBienHandler.getTipoBienOrThrow(request.tipoBien(), request.fechaVencimiento(), request.usado());
        Bien bien = bienRepository.create(subcategoria, request.descripcion(), request.path_foto(), tipoBien);
        return toResponse(bien);
    }
    private Subcategoria getSubcategoria(SubcategoriaRequest subReq) {
        return null;
        //TODO: REVISAR
        /*Subcategoria subcategoria = subcategoriaRepository.findByID(subReq.id());
        if(subcategoria == null) {

            subcategoria = subcategoriaRepository.create(subReq.nombre(),);
        }
    }
    private void validateRequest(BienRequest request) {
        /*
        TODO: REVISAR
        if(request == null) throw new BusinessException("El body de la Necesidad no debe ser nulo");
        if(request.tipoBien() == null) throw new BusinessException("El Tipo de Bien no debe ser nulo");
        if(request.subcategoria() == null || request.subcategoria().nombre() == null) throw new BusinessException("La Subcategoria del Bien no debe ser nula");
        if(request.categoria() == null || request.categoria().nombre() == null) throw new BusinessException("La Subcategoria del Bien no debe ser nula");
    }
    @Override
    public BienResponse update(Long idBien, BienRequest request) {
        return null;
        //TODO: REVISAR
        /*validateRequest(request);
        Subcategoria subcategoria = this.getSubcategoria(request.subcategoria());
        TipoBien tipoBien = TipoBienHandler.getTipoBienOrThrow(request.tipoBien(), request.fechaVencimiento(), request.usado());
        Bien bien = bienRepository.update(idBien, subcategoria, request.descripcion(), request.path_foto(), tipoBien);
        return toResponse(bien);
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
        return null;
        //TODO: REVISAR
        /*TipoBienData tipoBien = TipoBienHandler.getTipoBienDataOrThrow(bien.getTipoBien());
        SubcategoriaResponse subcategoria = subcategoriaService.toResponse(subcategoriaRepository.findByID(bien.getSubcategoria().getId()));
        CategoriaResponse categoria = categoriaService.toResponse(categoriaRepository.findByID(subcategoria.getCategoria().getId()));
        return new BienResponse(bien.getId(),
                bien.getDescripcion(),
                bien.getPath_foto(),
                categoria,
                subcategoria,
                tipoBien,
                tipoBien.fechaVencimiento(),
                tipoBien.usado());
    }*/


}
