package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.PersonaJuridica;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;

public interface DonanteService {
    DonanteResponse crearHumano(@RequestBody CreateDonanteHumanoRequest request);
    void validateCreateRequest(CreateDonanteHumanoRequest request);
    DonanteResponse crearJuridico(@RequestBody CreateDonanteJuridicoRequest request);
    void validateCreateRequest(CreateDonanteJuridicoRequest request);
    List<DonanteResponse> findAll();
    DonanteResponse findByID(Long id);
    DonanteResponse toResponse(PersonaHumana humano);
    DonanteResponse toResponse(PersonaJuridica juridico);
}
