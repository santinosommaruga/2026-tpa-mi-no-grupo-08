package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.create.CreateDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.update.UpdateDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;

import java.util.List;

public interface DonacionService {
    DonacionResponse crearDonacion(CreateDonacionRequest request);
    DonacionResponse actualizarDonacion(Long idDonacion, UpdateDonacionRequest request);
    List<DonacionResponse> findAll();
    DonacionResponse findByID(Long idDonacion);
    void deleteByID(Long idDonacion);
    DonacionResponse toResponse(Donacion Donacion);
}
