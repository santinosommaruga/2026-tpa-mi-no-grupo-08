package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.CreateSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.UpdateSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.SolicitudNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.services.SolicitudService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class SolicitudServiceImpl implements SolicitudService {
    @Override
    public SolicitudResponse crearSolicitud(CreateSolicitudRequest request) {
        return null;
    }

    @Override
    public SolicitudResponse actualizarSolicitud(Long idSolicitud, UpdateSolicitudRequest request) {
        return null;
    }

    @Override
    public List<SolicitudResponse> findAll() {
        return List.of();
    }

    @Override
    public SolicitudResponse findByID(Long idSolicitud) {
        return null;
    }

    @Override
    public void deleteByID(Long idSolicitud) {

    }

    @Override
    public SolicitudResponse toResponse(SolicitudNecesidad solicitud) {
        return null;
    }
}
