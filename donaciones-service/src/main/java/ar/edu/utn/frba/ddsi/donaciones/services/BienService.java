package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.CreateBienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.UpdateBienRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;

import java.util.List;

public interface BienService {
    BienResponse crearBien(CreateBienRequest request);
    BienResponse actualizarBien(Long idBien, UpdateBienRequest request);
    List<BienResponse> findAll();
    BienResponse findByID(Long idBien);
    void deleteByID(Long idBien);
    BienResponse toResponse(Bien bien);
}
