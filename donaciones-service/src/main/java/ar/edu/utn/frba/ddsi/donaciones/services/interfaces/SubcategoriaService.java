package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.BienesSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.ColeccionSubcategoriasResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.data.SubcategoriasSegunCategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.NecesidadesSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;

import java.time.LocalDate;
import java.util.List;

public interface SubcategoriaService{
    SubcategoriaResponse create(SubcategoriaRequest request);
    SubcategoriaResponse update(Long idSubcategoria, SubcategoriaRequest request);

    ColeccionSubcategoriasResponse findAll();
    SubcategoriaResponse findByID(Long idSubcategoria);

    SubcategoriaResponse findOrCreate(SubcategoriaRequest subcategoriaRequest);

    // todo esto lo usa el service de categorias
    SubcategoriasSegunCategoriaResponse findByCategoria(Long idCategoria);

    NecesidadesSegunSubcategoriaResponse findNecesidades(Long idSubcategoria, LocalDate fechaInicio, LocalDate fechaFin);
    DonacionesSegmentadasSegunSubcategoriaResponse findDonacionesSegmentadas(Long idSubcategoria, LocalDate fechaInicio, LocalDate fechaFin);
    BienesSegunSubcategoriaResponse findBienes(Long idSubcategoria);

    Subcategoria getSubcategoria(Long idSubcategoria);
    Subcategoria getSubcategoria(SubcategoriaRequest subcategoriaRequest);

    SubcategoriaResponse toResponse(Subcategoria domain);

    void delete(Long idSubcategoria);

    void deleteByCategoria(Long idCategoria);
}
