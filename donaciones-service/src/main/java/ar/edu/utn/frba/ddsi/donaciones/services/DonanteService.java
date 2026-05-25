package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.representante.CreateRepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.representante.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.PersonaJuridica;

import java.util.List;

public interface DonanteService {
    DonanteResponse crearHumano(CreateDonanteHumanoRequest request);
    void validateCreateRequest(CreateDonanteHumanoRequest request);
    DonanteResponse crearJuridico(CreateDonanteJuridicoRequest request);
    void validateCreateRequest(CreateDonanteJuridicoRequest request);
    RepresentanteResponse crearRepresentante(CreateRepresentanteRequest request);
    void validateCreateRequest(CreateRepresentanteRequest request);
    List<DonanteResponse> findAll();
    DonanteResponse findByID(Long id);
    DonanteResponse toResponse(PersonaHumana humano);
    DonanteResponse toResponse(PersonaJuridica juridico);
    RepresentanteResponse toResponse(Representante representante);
}
