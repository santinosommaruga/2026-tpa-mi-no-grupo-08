package ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.services.GenericService;

public interface DonacionService extends GenericService<Donacion, DonacionRequest, DonacionResponse> {}
