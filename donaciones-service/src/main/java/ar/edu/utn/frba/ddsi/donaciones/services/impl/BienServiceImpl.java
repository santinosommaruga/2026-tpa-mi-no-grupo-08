package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.CreateBienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.UpdateBienRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;
import ar.edu.utn.frba.ddsi.donaciones.repositories.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.BienService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class BienServiceImpl implements BienService {
    private final BienRepository bienRepository;
    @Override
    public BienResponse crearBien(CreateBienRequest request) {
        return null;
    }

    @Override
    public BienResponse actualizarBien(Long idBien, UpdateBienRequest request) {
        return null;
    }

    @Override
    public List<BienResponse> findAll() {
        return List.of();
    }

    @Override
    public BienResponse findByID(Long idBien) {
        return null;
    }

    @Override
    public void deleteByID(Long idBien) {

    }

    @Override
    public BienResponse toResponse(Bien bien) {
        return null;
    }
}
