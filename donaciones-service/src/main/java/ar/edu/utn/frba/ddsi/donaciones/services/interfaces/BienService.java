package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.tipoBien.BienesSegunTipoBienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.tipoBien.BienesSegunTipoBienResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;

import java.util.List;

public interface BienService {
    BienResponse create(BienRequest request);
    BienResponse update(Long idBien, BienRequest request);

    ColeccionBienesResponse findAll();
    BienResponse findByID(Long idBien);

    BienResponse findOrCreate(BienRequest request);

    BienesSegunTipoBienResponse findByTipoBien(BienesSegunTipoBienRequest request);
    // todo esto lo usa el subcategoria service
    BienesSegunSubcategoriaResponse findBySubcategoria(Long idSubcategoria);
    // todo esto lo usa el categoria service
    BienesSegunCategoriaResponse findByCategoria(Long idCategoria);

    Bien getBien(Long idBien);

    Bien getBien(BienRequest bienRequest);
    List<Bien> getBienes(List<BienRequest> bienes);

    BienResponse toResponse(Bien bien);
    List<BienResponse> toResponse(List<Bien> bienes);

    void delete(Long idBien);

}
