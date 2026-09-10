package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienesSegunCategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienesSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.data.SubcategoriasSegunCategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.NecesidadesSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;

import java.util.List;

public interface SubcategoriaService{
    SubcategoriaResponse create(SubcategoriaRequest request);
    SubcategoriaResponse update(Long id, SubcategoriaRequest request);

    List<SubcategoriaResponse> findAll();
    SubcategoriaResponse findByID(Long id);
    // todo esto lo usa el service de categorias
    SubcategoriasSegunCategoriaResponse findByCategoria(Long idCategoria);

    NecesidadesSegunSubcategoriaResponse findNecesidades(Long idSubcategoria);
    DonacionesSegmentadasSegunSubcategoriaResponse findDonacionesSegmentadas(Long idSubcategoria);
    BienesSegunSubcategoriaResponse findBienes(Long idSubcategoria);

    SubcategoriaResponse toResponse(Subcategoria domain);

    void delete(Long id);
}
