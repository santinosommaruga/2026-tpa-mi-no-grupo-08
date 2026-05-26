package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.CreateNecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.UpdateNecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.SolicitudNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.services.NecesidadService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class NecesidadServiceImpl implements NecesidadService {
    @Override
    public NecesidadResponse crearNecesidad(CreateNecesidadRequest request) {
        return null;
    }

    @Override
    public NecesidadResponse toResponse(SolicitudNecesidad necesidad) {
        return null;
    }

    @Override
    public List<NecesidadResponse> findAll() {
        return null;
    }

    @Override
    public NecesidadResponse findByID(Long id) {
        return null;
    }

    @Override
    public NecesidadResponse actualizarNecesidad(Long id, UpdateNecesidadRequest request) {
        return null;
    }

    @Override
    public void deleteByID(Long id) {

    }
}
