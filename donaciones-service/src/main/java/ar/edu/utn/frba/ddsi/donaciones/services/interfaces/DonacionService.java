package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionesSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;

import java.util.List;

public interface DonacionService{
    DonacionResponse create(DonacionRequest request);
    DonacionResponse update(Long idDonacion, DonacionRequest request);

    List<DonacionResponse> findAll();
    DonacionResponse findByID(Long idDonacion);

    DonacionesSegmentadasSegunDonacionResponse findDonacionesSegmentadas(Long idDonacion);
    // todo esto lo usa el donante service
    DonacionesSegunDonanteResponse findByDonante(Long idDonante);

    DonacionResponse toResponse(Donacion donacion);

    void delete(Long idDonacion);
}
