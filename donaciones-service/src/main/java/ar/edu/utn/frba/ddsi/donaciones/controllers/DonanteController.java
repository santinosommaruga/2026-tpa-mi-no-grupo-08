package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.representante.CreateRepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.representante.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.update.UpdateDonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.update.UpdateDonanteJuridicoRequest;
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
    @PostMapping("/humano")
    @ResponseStatus(HttpStatus.CREATED)
    public DonanteResponse crearHumano(@RequestBody CreateDonanteHumanoRequest request) {
        return donanteService.crearHumano(request);
    }
    @PostMapping("/juridico")
    @ResponseStatus(HttpStatus.CREATED)
    public DonanteResponse crearJuridico(@RequestBody CreateDonanteJuridicoRequest request) {
        return donanteService.crearJuridico(request);
    }
    @GetMapping
    @ResponseStatus(HttpStatus.FOUND)
    public List<DonanteResponse> findAll(@RequestParam(name = "tipo", required = false) String tipo) {
        return donanteService.findAll(tipo);
    }
    @GetMapping("/{idDonante}")
    @ResponseStatus(HttpStatus.FOUND)
    public DonanteResponse findByID(@PathVariable Long idDonante) {
        return donanteService.findByID(idDonante);
    }
    @PutMapping("/humano/{idDonante}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public DonanteResponse actualizarHumano(@PathVariable Long idDonante, @RequestBody UpdateDonanteHumanoRequest request) {
        return donanteService.updateHumano(idDonante, request);
    }
    @PutMapping("/juridico/{idJuridico}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public DonanteResponse actualizarJuridico(@PathVariable Long idJuridico, @RequestBody UpdateDonanteJuridicoRequest request) {
        return donanteService.updateJuridico(idJuridico, request);
    }
    @DeleteMapping("/{idDonante}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDonante(@PathVariable Long idDonante) {
        donanteService.deleteByID(idDonante);
    }
}
