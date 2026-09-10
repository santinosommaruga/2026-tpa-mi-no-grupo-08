package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienesSegunCategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienesSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.tipoBien.BienesSegunTipoBienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.tipoBien.BienesSegunTipoBienResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;

import java.util.List;

public interface BienService {
    BienResponse create(BienRequest request);
    BienResponse update(Long id, BienRequest request);

    List<BienResponse> findAll();
    BienResponse findByID(Long id);
    BienesSegunTipoBienResponse findByTipoBien(BienesSegunTipoBienRequest request);

    // todo esto lo usa el subcategoria service
    BienesSegunSubcategoriaResponse findBySubcategoria(Long idSubcategoria);
    // todo esto lo usa el categoria service
    BienesSegunCategoriaResponse findByCategoria(Long idCategoria);

    BienResponse toResponse(Bien domain);

    void delete(Long id);
}
