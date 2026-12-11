package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones.PropuestasDashboardResponse;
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
    // Esto lo usa el donante service
    DonacionesSegunDonanteResponse findByDonante(Long idDonante, LocalDate fechaInicio, LocalDate fechaFin);
    // Esto lo usa el bien service
    DonacionesSegunBienResponse findByBien(Long idBien, LocalDate fechaInicio, LocalDate fechaFin);

    Donacion getDonacion(Long idDonacion);
    Donacion getDonacion(DonacionRequest donacionRequest);

    DonacionResponse toResponse(Donacion donacion);

    void delete(Long idDonacion);
    void deleteByDonante(Long idDonante);

    // TODO: ELiminar ésto, va en DonacionSegmentada
    /*void procesoMatchmaking();
    void asignarDonacionDePropuesta(Long idPropuesta);
    PropuestasDashboardResponse obtenerPropuestasParaDashboard();*/

}
