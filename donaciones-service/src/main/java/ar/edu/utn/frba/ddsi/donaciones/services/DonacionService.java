package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.create.CreateDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;

import java.util.List;

public interface DonacionService {
  DonacionResponse toResponse(Donacion donacion);
  List<DonacionResponse> findAll();
  DonacionResponse create(CreateDonacionRequest request);
  void validateCreateRequest(CreateDonacionRequest request);
}
