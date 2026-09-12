package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.ColeccionDonacionesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionesSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;

import java.time.LocalDate;

public interface DonacionService{
    DonacionResponse create(DonacionRequest request);
    DonacionResponse update(Long idDonacion, DonacionRequest request);

    ColeccionDonacionesResponse findAll(LocalDate fechaInicio, LocalDate fechaFin);
    DonacionResponse findByID(Long idDonacion);

    DonacionResponse findOrCreate(DonacionRequest donacionRequest);

    DonacionesSegmentadasSegunDonacionResponse findDonacionesSegmentadas(Long idDonacion);
    // todo esto lo usa el donante service
    DonacionesSegunDonanteResponse findByDonante(Long idDonante, LocalDate fechaInicio, LocalDate fechaFin);

    Donacion getDonacion(Long idDonacion);
    Donacion getDonacion(DonacionRequest donacionRequest);

    DonacionResponse toResponse(Donacion donacion);

    void delete(Long idDonacion);
    void deleteByDonante(Long idDonante);

}
