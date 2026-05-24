package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.create.CreateDonacionRequest;

import java.util.List;

public interface DonacionService {
  List<DonacionResponse> findAll();
  DonacionResponse create(CreateDonacionRequest request);
  void validateCreateRequest(CreateDonacionRequest request);
}
