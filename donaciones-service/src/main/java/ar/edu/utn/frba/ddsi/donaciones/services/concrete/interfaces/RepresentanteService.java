package ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;
import ar.edu.utn.frba.ddsi.donaciones.services.GenericService;

public interface RepresentanteService extends GenericService<Representante, RepresentanteRequest, RepresentanteResponse> {}
