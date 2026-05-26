package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.representante.CreateRepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.representante.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.update.UpdateDonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.update.UpdateDonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.PersonaJuridica;

import java.util.List;

public interface DonanteService {
    DonanteResponse crearHumano(CreateDonanteHumanoRequest request);
    void validateCreateRequest(CreateDonanteHumanoRequest request);
    DonanteResponse crearJuridico(CreateDonanteJuridicoRequest request);
    void validateCreateRequest(CreateDonanteJuridicoRequest request);
    List<DonanteResponse> findAll(String tipo);
    DonanteResponse updateHumano(Long idDonante, UpdateDonanteHumanoRequest request);
    void validateUpdateRequest(Long idDonante, UpdateDonanteHumanoRequest request);
    DonanteResponse updateJuridico(UpdateDonanteJuridicoRequest request);
    void validateUpdateRequest(UpdateDonanteJuridicoRequest request);
    DonanteResponse findByID(Long id);
    void deleteByID(Long idDonante);


    DonanteResponse toResponse(Donante donante);
    DonanteResponse toResponse(PersonaHumana humano);
    DonanteResponse toResponse(PersonaJuridica juridico);
}
