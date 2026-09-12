package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.tipoBien.BienesSegunTipoBienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.tipoBien.BienesSegunTipoBienResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionesSegunBienResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunBienResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;

import java.time.LocalDate;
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

    DonacionesSegmentadasSegunBienResponse findDonacionesSegmentadas(Long idBien, LocalDate fechaInicio, LocalDate fechaFin);
    DonacionesSegunBienResponse findDonaciones(Long idBien, LocalDate fechaInicio, LocalDate fechaFin);

    Bien getBien(Long idBien);

    Bien getBien(BienRequest bienRequest);
    List<Bien> getBienes(List<BienRequest> bienes);

    BienResponse toResponse(Bien bien);
    List<BienResponse> toResponse(List<Bien> bienes);

    void delete(Long idBien);
    void deleteBySubcategoria(Long idSubcategoria);
}
