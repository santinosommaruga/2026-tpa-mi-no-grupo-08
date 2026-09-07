package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;

import java.util.List;

public interface BienService {
    BienResponse create(BienRequest request);
    BienResponse update(Long id, BienRequest request);
    List<BienResponse> findAll();
    BienResponse findByID(Long id);
    void delete(Long id);
    BienResponse toResponse(Bien domain);
}
