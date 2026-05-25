package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.representante.CreateRepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.representante.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.services.DonanteService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donantes")
@AllArgsConstructor
public class DonanteController {
    private final DonanteService donanteService;
    @PostMapping("/crear/humano")
    @ResponseStatus(HttpStatus.CREATED)
    public DonanteResponse crearHumano(@RequestBody CreateDonanteHumanoRequest request) {
        return donanteService.crearHumano(request);
    }
    @PostMapping("/crear/representante")
    @ResponseStatus(HttpStatus.CREATED)
    public RepresentanteResponse crearRepresentante(@RequestBody CreateRepresentanteRequest request) {
        return donanteService.crearRepresentante(request);
    }
    @PostMapping("/crear/juridico")
    @ResponseStatus(HttpStatus.CREATED)
    public DonanteResponse crearJuridico(@RequestBody CreateDonanteJuridicoRequest request) {
        return donanteService.crearJuridico(request);
    }
    @GetMapping
    @ResponseStatus(HttpStatus.FOUND)
    public List<DonanteResponse> findAll() {
        return donanteService.findAll();
    }
    @GetMapping("/{idDonante}")
    @ResponseStatus(HttpStatus.FOUND)
    public DonanteResponse findByID(@PathVariable Long idDonante) {
        return donanteService.findByID(idDonante);
    }
}
