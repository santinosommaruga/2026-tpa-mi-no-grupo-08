package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.create.CreateDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;

public interface DonanteService {
    Donante createDonante(CreateDonanteRequest request);
    void validateCreateRequest(CreateDonanteRequest request);
}
